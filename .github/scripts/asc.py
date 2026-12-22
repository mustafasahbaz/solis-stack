#!/usr/bin/env python3
"""App Store Connect API yardimcisi: gecici dagitim sertifikasi + App Store profili olustur / sil.
Kullanim: asc.py setup | asc.py cleanup   (anahtar icerigi hicbir zaman yazdirilmaz)"""
import os, sys, time, json, base64, subprocess, requests, jwt

T = os.environ["RUNNER_TEMP"]
D = os.path.join(T, "sign"); os.makedirs(D, exist_ok=True)
STATE = os.path.join(D, "state.json")
API = "https://api.appstoreconnect.apple.com/v1"
BUNDLE = "com.yigastech.solisstack"

def token():
    key = open(os.path.join(T, "keys", "AuthKey.p8")).read()
    now = int(time.time())
    return jwt.encode({"iss": os.environ["ASC_ISSUER_ID"], "iat": now, "exp": now + 900, "aud": "appstoreconnect-v1"},
                      key, algorithm="ES256", headers={"kid": os.environ["ASC_KEY_ID"], "typ": "JWT"})

def call(method, path, **kw):
    r = requests.request(method, API + path, headers={"Authorization": "Bearer " + token()}, timeout=60, **kw)
    if r.status_code >= 300:
        print(f"HATA {method} {path}: {r.status_code}\n{r.text[:800]}"); sys.exit(1)
    return r.json() if r.text else {}

def sh(*a):
    subprocess.run(a, check=True)

def setup():
    keyf, csrf = os.path.join(D, "dist.key"), os.path.join(D, "dist.csr")
    sh("/usr/bin/openssl", "genrsa", "-out", keyf, "2048")
    sh("/usr/bin/openssl", "req", "-new", "-key", keyf, "-out", csrf, "-subj", "/CN=Solis CI/O=Solis/C=TR")
    csr = open(csrf).read()
    cert = call("POST", "/certificates", json={"data": {"type": "certificates", "attributes": {"certificateType": "IOS_DISTRIBUTION", "csrContent": csr}}})["data"]
    state = {"cert": cert["id"]}
    json.dump(state, open(STATE, "w"))
    open(os.path.join(D, "dist.cer"), "wb").write(base64.b64decode(cert["attributes"]["certificateContent"]))
    print("sertifika olusturuldu")
    bids = call("GET", "/bundleIds", params={"filter[identifier]": BUNDLE, "filter[platform]": "IOS", "limit": 50})["data"]
    bid = [b for b in bids if b["attributes"]["identifier"] == BUNDLE][0]["id"]
    name = "Solis CI " + os.environ.get("RUN_NO", str(int(time.time())))
    prof = call("POST", "/profiles", json={"data": {"type": "profiles", "attributes": {"name": name, "profileType": "IOS_APP_STORE"},
        "relationships": {"bundleId": {"data": {"type": "bundleIds", "id": bid}}, "certificates": {"data": [{"type": "certificates", "id": cert["id"]}]}}}})["data"]
    state.update({"profile": prof["id"], "name": name, "uuid": prof["attributes"]["uuid"]})
    json.dump(state, open(STATE, "w"))
    open(os.path.join(D, "dist.mobileprovision"), "wb").write(base64.b64decode(prof["attributes"]["profileContent"]))
    print("profil olusturuldu:", name)

def cleanup():
    if not os.path.exists(STATE):
        return
    st = json.load(open(STATE))
    for kind, path in (("profile", "/profiles/"), ("cert", "/certificates/")):
        if st.get(kind):
            try:
                r = requests.delete(API + path + st[kind], headers={"Authorization": "Bearer " + token()}, timeout=60)
                print(kind, "silindi:", r.status_code)
            except Exception as e:
                print(kind, "silinemedi:", e)

def prune_dev():
    """Gelistirme sertifikasi siniri dolunca arsivleme basarisiz olur: eski gelistirme sertifikalarini iptal et."""
    for t in ("IOS_DEVELOPMENT", "DEVELOPMENT"):
        r = requests.get(API + "/certificates", headers={"Authorization": "Bearer " + token()}, params={"filter[certificateType]": t, "limit": 200}, timeout=60)
        if r.status_code >= 300:
            print("liste hatasi", t, r.status_code); continue
        for c in r.json().get("data", []):
            d = requests.delete(API + "/certificates/" + c["id"], headers={"Authorization": "Bearer " + token()}, timeout=60)
            print("gelistirme sertifikasi iptal:", t, d.status_code)

if __name__ == "__main__":
    {"setup": setup, "cleanup": cleanup, "prune_dev": prune_dev}[sys.argv[1]]()
