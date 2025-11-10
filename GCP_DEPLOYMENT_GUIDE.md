# 🚀 Complete GCP Deployment Guide for Java Application

## 📋 Table of Contents
1. [Prerequisites Setup](#prerequisites-setup)
2. [Local Testing](#local-testing)
3. [Prepare for Deployment](#prepare-for-deployment)
4. [Deploy to Cloud Run (Easiest)](#deploy-to-cloud-run)
5. [Deploy to GKE (Kubernetes)](#deploy-to-gke)
6. [Monitor & Troubleshoot](#monitor--troubleshoot)

---

## Prerequisites Setup

### Step 1: Install Required Tools

**On Windows PowerShell:**

```powershell
# 1. Install Google Cloud SDK (https://cloud.google.com/sdk/docs/install-sdk)
# Download from: https://dl.google.com/dl/cloudsdk/channels/rapid/GoogleCloudSDKInstaller.exe

# 2. Verify installation
gcloud --version
gcloud auth login

# 3. Install Docker (https://www.docker.com/products/docker-desktop)
docker --version

# 4. Authenticate Docker with Google Cloud
gcloud auth configure-docker us-central1-docker.pkg.dev
```

### Step 2: Set Up GCP Project

```powershell
# Set your project ID
$PROJECT_ID = "your-project-id"  # Replace with your actual project ID
$REGION = "us-central1"

# Set default project
gcloud config set project $PROJECT_ID

# Enable required APIs
gcloud services enable compute.googleapis.com
gcloud services enable run.googleapis.com
gcloud services enable container.googleapis.com
gcloud services enable artifactregistry.googleapis.com
gcloud services enable cloudbuild.googleapis.com
```

---

## Local Testing

### Test Application Locally

```powershell
# Navigate to project directory
cd "c:\Users\sumit\Downloads\java_application_gcp"

# Build the application
mvn clean package -DskipTests

# Run the application
mvn spring-boot:run

# The app will be available at: http://localhost:8080
```

### Test Docker Image Locally

```powershell
# Build Docker image
docker build -t java-gcp-app:latest .

# Run Docker container
docker run -p 8080:8080 java-gcp-app:latest

# Test the app
# Open browser: http://localhost:8080
# Or use curl: curl http://localhost:8080

# To stop the container
# Press Ctrl+C
```

---

## Prepare for Deployment

### Step 1: Create Artifact Registry Repository

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"

# Create Docker repository
gcloud artifacts repositories create java-app `
  --repository-format=docker `
  --location=$REGION `
  --description="Docker repository for Java app"

# Verify
gcloud artifacts repositories list
```

### Step 2: Configure Docker Authentication

```powershell
$REGION = "us-central1"
$PROJECT_ID = "your-project-id"

# Configure Docker authentication
gcloud auth configure-docker $REGION-docker.pkg.dev

# Test authentication
docker pull $REGION-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest 2>&1
# This may fail initially, which is OK
```

### Step 3: Build and Push Docker Image to GCP

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"
$IMAGE_NAME = "gcp-java-app"

# Build Docker image with GCP tag
docker build -t $REGION-docker.pkg.dev/$PROJECT_ID/java-app/$IMAGE_NAME:latest .

# Push to Artifact Registry
docker push $REGION-docker.pkg.dev/$PROJECT_ID/java-app/$IMAGE_NAME:latest

# Verify push was successful
gcloud artifacts docker images list $REGION-docker.pkg.dev/$PROJECT_ID/java-app
```

---

## Deploy to Cloud Run (Easiest)

### Option 1: Deploy Using gcloud Command

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"
$SERVICE_NAME = "java-gcp-app"

# Deploy to Cloud Run
gcloud run deploy $SERVICE_NAME `
  --image $REGION-docker.pkg.dev/$PROJECT_ID/java-app/$SERVICE_NAME:latest `
  --platform managed `
  --region $REGION `
  --memory 512Mi `
  --cpu 1 `
  --allow-unauthenticated `
  --port 8080

# The output will show your service URL
# Example: https://java-gcp-app-xxxxxxxxx.a.run.app
```

### Option 2: Deploy Using Cloud Console

1. Go to [Cloud Console](https://console.cloud.google.com)
2. Navigate to **Cloud Run**
3. Click **Create Service**
4. Select your Docker image from Artifact Registry
5. Configure:
   - Service name: `java-gcp-app`
   - Region: `us-central1`
   - Memory: `512Mi`
   - CPU: `1`
   - Allow unauthenticated invocations
6. Click **Create**

### View Service Details

```powershell
$SERVICE_NAME = "java-gcp-app"
$REGION = "us-central1"

# Get service details
gcloud run services describe $SERVICE_NAME `
  --platform managed `
  --region $REGION

# Get service URL
gcloud run services describe $SERVICE_NAME `
  --platform managed `
  --region $REGION `
  --format='value(status.url)'
```

---

## Deploy to GKE

### Step 1: Create GKE Cluster

```powershell
$PROJECT_ID = "your-project-id"
$CLUSTER_NAME = "java-app-cluster"
$ZONE = "us-central1-a"
$NUM_NODES = 1

# Create cluster (takes ~5-10 minutes)
gcloud container clusters create $CLUSTER_NAME `
  --zone $ZONE `
  --num-nodes $NUM_NODES `
  --machine-type n1-standard-1 `
  --enable-ip-alias

# Get cluster credentials
gcloud container clusters get-credentials $CLUSTER_NAME --zone $ZONE
```

### Step 2: Deploy Application to GKE

```powershell
$PROJECT_ID = "your-project-id"
$REGION = "us-central1"
$SERVICE_NAME = "java-gcp-app"

# Update kubernetes.yaml with your image
$kubernetesFile = "kubernetes.yaml"
$imageUrl = "$REGION-docker.pkg.dev/$PROJECT_ID/java-app/$SERVICE_NAME:latest"

# Replace placeholder in kubernetes.yaml
(Get-Content $kubernetesFile) -replace "YOUR_PROJECT_ID", $PROJECT_ID | Set-Content $kubernetesFile

# Deploy to Kubernetes
kubectl apply -f kubernetes.yaml

# Check deployment status
kubectl get deployments
kubectl get pods
kubectl get services
```

### Step 3: Access GKE Application

```powershell
# Get the external IP (may take 1-2 minutes)
kubectl get services java-app-service --watch

# Once EXTERNAL-IP appears, visit that IP in your browser
# Example: http://34.xxx.xxx.xxx
```

---

## Monitor & Troubleshoot

### View Logs

**Cloud Run:**
```powershell
$SERVICE_NAME = "java-gcp-app"
$REGION = "us-central1"

# View recent logs
gcloud run logs read $SERVICE_NAME `
  --platform managed `
  --region $REGION `
  --limit 50

# Stream logs in real-time
gcloud run logs read $SERVICE_NAME `
  --platform managed `
  --region $REGION `
  --follow
```

**GKE:**
```powershell
# View pod logs
kubectl logs -l app=java-app --tail=100

# Stream logs
kubectl logs -l app=java-app -f

# View pod details
kubectl describe pod <pod-name>
```

### Health Checks

```powershell
# Test Cloud Run endpoint
$SERVICE_URL = "https://your-service-url.a.run.app"
curl $SERVICE_URL

# Test form submission
curl -X POST "$SERVICE_URL/api/submit" -d "name=TestUser"
```

### Scaling Configuration

**Cloud Run:**
```powershell
$SERVICE_NAME = "java-gcp-app"
$REGION = "us-central1"

# Update max instances
gcloud run services update $SERVICE_NAME `
  --region $REGION `
  --max-instances 10 `
  --platform managed
```

**GKE:**
```powershell
# Scale deployment
kubectl scale deployment java-app --replicas=3

# Auto-scaling
kubectl autoscale deployment java-app `
  --min=1 `
  --max=5 `
  --cpu-percent=80
```

### Troubleshoot Common Issues

**Issue: Image not found**
```powershell
# Verify image in Artifact Registry
gcloud artifacts docker images list $REGION-docker.pkg.dev/$PROJECT_ID/java-app

# Re-push if needed
docker push $REGION-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest
```

**Issue: Permission denied**
```powershell
# Re-authenticate
gcloud auth login
gcloud auth application-default login

# Set project
gcloud config set project $PROJECT_ID
```

**Issue: Service not responding**
```powershell
# Check logs
gcloud run logs read $SERVICE_NAME --platform managed --region $REGION --limit 100

# Verify Docker image runs locally
docker run -p 8080:8080 $REGION-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest
```

---

## 🧹 Cleanup Resources

### Remove Cloud Run Service

```powershell
gcloud run services delete $SERVICE_NAME `
  --platform managed `
  --region $REGION
```

### Remove GKE Cluster

```powershell
gcloud container clusters delete $CLUSTER_NAME --zone $ZONE
```

### Remove Artifact Registry Repository

```powershell
gcloud artifacts repositories delete java-app --location $REGION
```

### Delete Docker Images

```powershell
# Remove local images
docker rmi $REGION-docker.pkg.dev/$PROJECT_ID/java-app/gcp-java-app:latest
docker rmi java-gcp-app:latest
```

---

## 💰 Cost Estimation

### Cloud Run (Recommended for Low Cost)
- **Free tier**: 180,000 vCPU-seconds/month + 360,000 GiB-seconds/month
- **After free tier**: ~$0.00001667 per vCPU-second
- **Typical cost**: $0-5/month for light usage

### GKE
- **Cluster management**: Free
- **Compute**: $0.0475/hour per node (n1-standard-1 in us-central1)
- **Typical cost**: ~$35/month for 1 node running 24/7

---

## 📚 Additional Resources

- [Cloud Run Documentation](https://cloud.google.com/run/docs)
- [GKE Documentation](https://cloud.google.com/kubernetes-engine/docs)
- [Artifact Registry](https://cloud.google.com/artifact-registry/docs)
- [Google Cloud SDK Commands](https://cloud.google.com/sdk/gcloud/reference)

---

## ✅ Next Steps

1. Replace `your-project-id` with your actual GCP project ID
2. Choose deployment method (Cloud Run or GKE)
3. Follow the corresponding deployment steps
4. Monitor your application using the provided commands
5. Clean up resources when done to avoid unnecessary charges

**Happy Deploying! 🎉**
