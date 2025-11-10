cd c:\Users\sumit\Downloads\java_application_gcp

git init
git add .
git commit -m "Deploy my app"
git remote add origin https://github.com/sumitpatel0718/java-gcp-app.git
git branch -M main
git push -u origin main# ⚡ GO LIVE RIGHT NOW - 4 SIMPLE STEPS

## Your project: `java-application-sumit`

---

## STEP 1️⃣: Open Cloud Console
```
https://console.cloud.google.com
```
(Log in with your GCP account)

---

## STEP 2️⃣: Enable 3 APIs
Search each in the search box at top, click ENABLE:
- ✅ Cloud Run API
- ✅ Cloud Build API  
- ✅ Artifact Registry API

(1 minute total)

---

## STEP 3️⃣: Click Terminal Icon
- Top right corner: **>_** icon
- Click it
- Black terminal opens at bottom

---

## STEP 4️⃣: Copy-Paste This Command
```bash
cd /tmp && git clone <your-repo> java_app && cd java_app && gcloud run deploy java-gcp-app --source . --platform managed --region us-central1 --allow-unauthenticated --memory 512Mi
```

OR if local:

Upload folder in Cloud Shell, then:
```bash
cd java_application_gcp
gcloud run deploy java-gcp-app --source . --platform managed --region us-central1 --allow-unauthenticated --memory 512Mi
```

Press ENTER ↩️

---

## 🎉 DONE! 

Your app URL appears in the output:
```
https://java-gcp-app-XXXXX.a.run.app
```

**Click it. Your app is LIVE!** 🚀

---

## That's All!

- ✅ App is public
- ✅ Auto-scaling works
- ✅ FREE tier covers it
- ✅ HTTPS secured

**Congratulations!** Your Java app is on Google Cloud Platform! 🎊
