# ⚡ Quick Start Guide - GCP Deployment (5-10 Minutes)

## 🎯 Prerequisites Checklist
- ✅ Java 17 installed
- ✅ Maven installed
- ✅ Docker installed
- ✅ Google Cloud SDK installed (`gcloud --version`)
- ✅ GCP account with billing enabled
- ✅ Logged into Google Cloud (`gcloud auth login`)

---

## 🚀 Fastest Deployment Path (Cloud Run)

### 1️⃣ Set Your GCP Project (1 minute)

**Copy-Paste in PowerShell:**
```powershell
$PROJECT_ID = "your-project-id"
gcloud config set project $PROJECT_ID
gcloud services enable artifactregistry.googleapis.com
gcloud services enable run.googleapis.com
gcloud auth configure-docker us-central1-docker.pkg.dev
```

### 2️⃣ Build & Push Docker Image (3 minutes)

**Copy-Paste in PowerShell:**
```powershell
cd "c:\Users\sumit\Downloads\java_application_gcp"
$PROJECT_ID = "your-project-id"
docker build -t us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest .
docker push us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest
```

### 3️⃣ Deploy to Cloud Run (1 minute)

**Copy-Paste in PowerShell:**
```powershell
$PROJECT_ID = "your-project-id"
gcloud run deploy java-gcp-app `
  --image us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest `
  --platform managed `
  --region us-central1 `
  --memory 512Mi `
  --cpu 1 `
  --allow-unauthenticated
```

### 4️⃣ Get Your Service URL ✅

```powershell
gcloud run services describe java-gcp-app `
  --platform managed `
  --region us-central1 `
  --format='value(status.url)'
```

**Your app is now live on GCP!** 🎉

---

## 📝 Step-by-Step Setup

### Step 1: Replace Project ID

```powershell
# Open PowerShell and run:
# IMPORTANT: Replace "your-project-id" with your actual GCP project ID!
# Find it here: https://console.cloud.google.com/home/dashboard

$PROJECT_ID = "your-actual-project-id-here"
echo $PROJECT_ID  # Verify it displays your project ID
```

### Step 2: Build Maven Project

```powershell
cd "c:\Users\sumit\Downloads\java_application_gcp"
mvn clean package -DskipTests
```

**Expected output:** `BUILD SUCCESS`

### Step 3: Build Docker Image

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"
$REPO = "java-app"
$IMAGE = "gcp-java-app"

# Create repository if it doesn't exist
gcloud artifacts repositories create $REPO `
  --repository-format=docker `
  --location=$REGION

# Build image
docker build -t $REGION-docker.pkg.dev/$PROJECT_ID/$REPO/$IMAGE:latest .

# Verify build
docker images | Select-String $IMAGE
```

### Step 4: Push to Artifact Registry

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"
$REPO = "java-app"
$IMAGE = "gcp-java-app"

# Push image
docker push $REGION-docker.pkg.dev/$PROJECT_ID/$REPO/$IMAGE:latest

# Verify push
gcloud artifacts docker images list $REGION-docker.pkg.dev/$PROJECT_ID/$REPO
```

### Step 5: Deploy to Cloud Run

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"
$REPO = "java-app"
$IMAGE = "gcp-java-app"

gcloud run deploy java-gcp-app `
  --image $REGION-docker.pkg.dev/$PROJECT_ID/$REPO/$IMAGE:latest `
  --platform managed `
  --region $REGION `
  --memory 512Mi `
  --cpu 1 `
  --allow-unauthenticated `
  --port 8080

# Copy the "Service URL" from output
```

### Step 6: Test Your Application

```powershell
# Set the URL from Step 5
$SERVICE_URL = "https://java-gcp-app-xxxxx.a.run.app"

# Test homepage
curl $SERVICE_URL

# Test form submission
curl -X POST "$SERVICE_URL/api/submit" -d "name=TestUser"

# Open in browser
Start-Process "$SERVICE_URL"
```

---

## 🔍 Verify Deployment

```powershell
# Check service status
gcloud run services describe java-gcp-app --region us-central1 --platform managed

# View logs (real-time)
gcloud run logs read java-gcp-app --platform managed --region us-central1 --follow

# Check if service is responding
curl https://your-service-url-here.a.run.app
```

---

## 🚨 Troubleshooting

### Error: "Project not found"
```powershell
# Verify project ID
gcloud projects list
# Copy your PROJECT_ID from output and use it
```

### Error: "Permission denied"
```powershell
# Re-authenticate
gcloud auth login
gcloud config set project your-project-id
```

### Error: "Image not found"
```powershell
# Verify image was pushed
gcloud artifacts docker images list us-central1-docker.pkg.dev/$PROJECT_ID/java-app

# If missing, re-push:
docker push us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest
```

### Application not responding
```powershell
# Check logs for errors
gcloud run logs read java-gcp-app --platform managed --region us-central1 --limit 50

# Test locally with Docker
docker run -p 8080:8080 us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest
curl http://localhost:8080
```

---

## 💡 What You Now Have

✅ **Java Spring Boot Application**
- Modern responsive UI
- REST API endpoints
- Database-ready architecture

✅ **Docker Container**
- Multi-stage build
- Optimized for GCP
- Health checks included

✅ **Cloud Run Deployment**
- Serverless (auto-scaling)
- Low cost (~$0-5/month)
- No infrastructure to manage

---

## 📊 Cost Information

**Cloud Run Pricing:**
- Free: 180,000 vCPU-seconds/month
- Overages: $0.0000167 per vCPU-second
- **Typical app cost: FREE** (stays within free tier)

---

## 🔒 Security Notes

1. Your app is publicly accessible (allowed by `--allow-unauthenticated`)
2. For production, add authentication
3. Use Cloud IAM for access control
4. Enable Cloud Armor for DDoS protection

---

## 🛠️ Update Your Application

After making changes:

```powershell
$PROJECT_ID = "your-project-id"

# 1. Rebuild Docker image
docker build -t us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest .

# 2. Push to Artifact Registry
docker push us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest

# 3. Deploy new version
gcloud run deploy java-gcp-app `
  --image us-central1-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest `
  --platform managed `
  --region us-central1

# Done! New version is live
```

---

## 🧹 Cleanup (Stop Charges)

```powershell
$PROJECT_ID = "your-project-id"

# Delete Cloud Run service
gcloud run services delete java-gcp-app --region us-central1 --platform managed

# Delete Artifact Registry (optional)
gcloud artifacts repositories delete java-app --location us-central1
```

---

## 📞 Need Help?

1. **Java build issues**: `mvn clean package -DskipTests`
2. **Docker issues**: `docker build . && docker run -p 8080:8080 <image-id>`
3. **GCP issues**: Check Cloud Run Logs in Console
4. **See detailed guide**: Open `GCP_DEPLOYMENT_GUIDE.md`

---

**You're all set! Your Java app is now on GCP! 🚀**
