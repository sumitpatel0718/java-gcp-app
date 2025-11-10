# GCP Java Web Application

A simple, modern Java web application built with Spring Boot 3.2 and ready for deployment on Google Cloud Platform (GCP).

## 🎯 Features

- ✅ Modern, responsive UI with gradient design
- ✅ Spring Boot 3.2 framework
- ✅ Thymeleaf templating engine
- ✅ RESTful API endpoints
- ✅ Docker containerized
- ✅ GCP-ready deployment
- ✅ Health checks and monitoring

## 📋 Prerequisites

Before you begin, ensure you have:

- **Java 17** or higher installed
- **Maven 3.9+** installed
- **Docker** installed (for containerization)
- **Google Cloud SDK** installed
- **GCP Account** with billing enabled
- **Docker Hub account** (or Google Container Registry access)

## 🚀 Quick Start

### 1. Build Locally

```bash
# Navigate to project directory
cd java_application_gcp

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run
```

The application will start at: http://localhost:8080

### 2. Build Docker Image

```bash
# Build the Docker image
docker build -t java-gcp-app:latest .

# Run the container locally
docker run -p 8080:8080 java-gcp-app:latest
```

## 📦 GCP Deployment Steps

### Step 1: Set Up GCP Project

```bash
# Set your project ID
SET PROJECT_ID=your-gcp-project-id

# Set Google Cloud project
gcloud config set project %PROJECT_ID%

# Enable required APIs
gcloud services enable compute.googleapis.com
gcloud services enable run.googleapis.com
gcloud services enable container.googleapis.com
gcloud services enable artifactregistry.googleapis.com
```

### Step 2: Create Artifact Registry Repository (Optional but Recommended)

```bash
# Create a repository in Artifact Registry
gcloud artifacts repositories create java-app `
  --repository-format=docker `
  --location=us-central1 `
  --description="Docker repository for Java app"
```

### Step 3: Configure Docker Authentication

```bash
# Configure Docker to authenticate with Artifact Registry
gcloud auth configure-docker us-central1-docker.pkg.dev
```

### Step 4: Build and Push Docker Image to GCP

**Option A: Using Artifact Registry (Recommended)**

```bash
# Build and tag the image
docker build -t us-central1-docker.pkg.dev/%PROJECT_ID%/java-app/gcp-java-app:latest .

# Push to Artifact Registry
docker push us-central1-docker.pkg.dev/%PROJECT_ID%/java-app/gcp-java-app:latest
```

**Option B: Using Docker Hub**

```bash
# Tag your image
docker tag java-gcp-app:latest YOUR_DOCKERHUB_USERNAME/java-gcp-app:latest

# Push to Docker Hub
docker push YOUR_DOCKERHUB_USERNAME/java-gcp-app:latest
```

### Step 5: Deploy to Cloud Run (Serverless - Easiest Option)

```bash
# Deploy to Cloud Run
gcloud run deploy java-gcp-app `
  --image us-central1-docker.pkg.dev/%PROJECT_ID%/java-app/gcp-java-app:latest `
  --platform managed `
  --region us-central1 `
  --memory 512Mi `
  --cpu 1 `
  --allow-unauthenticated

# Display the service URL
gcloud run services describe java-gcp-app --platform managed --region us-central1
```

### Step 6: Alternative - Deploy to GKE (Kubernetes)

```bash
# Create a GKE cluster
gcloud container clusters create java-app-cluster `
  --zone us-central1-a `
  --num-nodes 1 `
  --machine-type n1-standard-1

# Get credentials
gcloud container clusters get-credentials java-app-cluster --zone us-central1-a

# Create a Kubernetes deployment (see kubernetes.yaml below)
kubectl apply -f kubernetes.yaml

# Expose the service
kubectl expose deployment java-app `
  --type=LoadBalancer `
  --port 80 `
  --target-port 8080

# Get the external IP
kubectl get services
```

### Step 7: Alternative - Deploy to App Engine

```bash
# Create app.yaml
echo "runtime: java17" > app.yaml
echo "entrypoint: java -jar app.jar" >> app.yaml
echo "env: standard" >> app.yaml

# Deploy
gcloud app deploy
```

## 📁 Project Structure

```
java_application_gcp/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/gcpdemo/
│   │   │       ├── Application.java
│   │   │       └── controller/
│   │   │           └── HomeController.java
│   │   └── resources/
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   └── about.html
│   │       └── application.properties
│   └── test/
├── Dockerfile
├── .dockerignore
├── .gitignore
├── pom.xml
└── README.md
```

## 🔍 Application Endpoints

- **GET /**: Home page
- **GET /about**: About page
- **POST /api/submit**: Submit form with name parameter

## 🛠️ Configuration

Edit `src/main/resources/application.properties` to configure:

```properties
server.port=8080
spring.application.name=GCP-Java-App
logging.level.root=INFO
```

## 📊 Monitoring and Logging

### View Cloud Run Logs

```bash
gcloud run logs read java-gcp-app --limit 50
```

### View Container Logs

```bash
kubectl logs -l app=java-app --tail=100
```

## 🧪 Testing

```bash
# Run unit tests
mvn test

# Run application
mvn spring-boot:run

# Test endpoints
curl http://localhost:8080
curl -X POST http://localhost:8080/api/submit -d "name=John"
```

## 🗑️ Cleanup

### Remove Cloud Run Service

```bash
gcloud run services delete java-gcp-app --platform managed --region us-central1
```

### Remove GKE Cluster

```bash
gcloud container clusters delete java-app-cluster --zone us-central1-a
```

### Remove Artifact Registry Repository

```bash
gcloud artifacts repositories delete java-app --location us-central1
```

## 📝 Environment Variables

```bash
# Set environment variables for the container
export JAVA_OPTS="-Xmx512m -Xms256m"
export SERVER_PORT=8080
```

## 🔐 Security Best Practices

1. **Use Service Accounts**: Create dedicated service accounts for deployments
2. **Network Security**: Use VPC and firewall rules
3. **Secrets Management**: Use Secret Manager for sensitive data
4. **IAM Roles**: Follow principle of least privilege
5. **Image Scanning**: Enable vulnerability scanning for container images

## 📚 Useful Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Google Cloud Run Documentation](https://cloud.google.com/run/docs)
- [Google Kubernetes Engine Docs](https://cloud.google.com/kubernetes-engine/docs)
- [Google Cloud SDK](https://cloud.google.com/sdk/docs)
- [Docker Documentation](https://docs.docker.com/)

## 🤝 Support

For issues and questions:
- Check GCP Console for service status
- Review application logs
- Verify authentication and permissions
- Check Docker image compatibility

## 📄 License

This project is open source and available under the MIT License.

---

**Happy Deploying! 🚀**
