# DevOps Project Implementation Guide

## 🎯 Overview

This guide walks you through implementing the DevOps CI/CD pipeline as described in the README, with **modernized configurations** for Java 11, updated dependencies, and production-ready best practices.

---

## 📋 Prerequisites Checklist

Before starting, ensure you have:
- [ ] AWS Account with EC2 access
- [ ] GitHub account with repository access
- [ ] Local machine with SSH client
- [ ] Basic understanding of Linux, Docker, Git, and Jenkins

---

## 🚀 Implementation Roadmap

### Phase 1: Jenkins Server Setup (Step 1)
### Phase 2: GitHub Integration (Step 2)  
### Phase 3: Maven Integration (Step 3)
### Phase 4: Docker Host Setup (Step 4)
### Phase 5: Docker-Jenkins Integration (Step 5)
### Phase 6: Build & Deploy Jobs (Steps 6-8)

---

## 📖 Detailed Steps

## Phase 1: Setup Jenkins Server

**Follow README Step 1** to:
1. Launch EC2 instance (t2.micro, Amazon Linux)
2. Configure security group (ports 22, 8080)
3. Install Java 11 (updated from Java 8):
   ```bash
   sudo yum install java-11-openjdk-devel -y
   java -version  # Verify Java 11
   ```
4. Install Jenkins from official repo
5. Enable and start Jenkins service
6. Access Jenkins UI at `http://<EC2-PUBLIC-IP>:8080`
7. Complete initial setup with admin password

**✅ Verification:** Jenkins dashboard is accessible and you can log in.

---

## Phase 2: Integrate GitHub with Jenkins

**Follow README Step 2** to:
1. Install Git on Jenkins EC2 instance:
   ```bash
   sudo yum install git -y
   git --version
   ```
2. Install GitHub Integration plugin in Jenkins UI
3. Configure Git in Jenkins (Manage Jenkins → Global Tool Configuration)

**📌 Important Update:**
- Your repository is at: `https://github.com/Derakings/Java-web-app.git`
- The branch is: `master`
- Project directory: `DevOps-Project-05/hello-world`

**✅ Verification:** Create a test Jenkins job that clones your repository.

---

## Phase 3: Integrate Maven with Jenkins

**Follow README Step 3** to:
1. Download and install Maven in `/opt`:
   ```bash
   cd /opt
   sudo wget https://dlcdn.apache.org/maven/maven-3/3.9.5/binaries/apache-maven-3.9.5-bin.tar.gz
   sudo tar -xvzf apache-maven-3.9.5-bin.tar.gz
   ```

2. Set environment variables in `~/.bash_profile`:
   ```bash
   # Java Home
   export JAVA_HOME=/usr/lib/jvm/java-11-openjdk
   
   # Maven Home
   export M2_HOME=/opt/apache-maven-3.9.5
   export M2=$M2_HOME/bin
   export PATH=$PATH:$M2_HOME/bin
   ```

3. Apply changes:
   ```bash
   source ~/.bash_profile
   mvn -version  # Should show Maven 3.9.5 and Java 11
   ```

4. Install Maven Integration plugin in Jenkins
5. Configure Maven and Java paths in Jenkins (Global Tool Configuration)

**📌 Key Differences from README:**
- Use Maven 3.9.5 (latest stable)
- Use Java 11 instead of Java 8
- All POM files already updated to Java 11

**✅ Verification:** Run `mvn --version` on Jenkins server and see Java 11.

---

## Phase 4: Setup Docker Host

**Follow README Step 4** to:
1. Launch second EC2 instance for Docker
2. Name it "docker-host" for clarity
3. Configure security group (ports 22, 8081-9000)
4. Install Docker:
   ```bash
   sudo yum install docker -y
   docker --version
   ```
5. Enable and start Docker service:
   ```bash
   sudo systemctl enable docker
   sudo systemctl start docker
   sudo systemctl status docker
   ```

### Create Customized Tomcat Container

**📌 Updated Approach:**

The project now includes a **modernized Dockerfile** with:
- Specific Tomcat version (9.0.82-jdk11)
- Non-root user for security
- Built-in health checks
- Fixed webapps directory issue

**Steps:**

1. Create working directory:
   ```bash
   sudo mkdir -p /opt/docker
   cd /opt/docker
   ```

2. Copy the Dockerfile from the repository:
   ```bash
   # The Dockerfile is already in hello-world/Dockerfile
   # It uses tomcat:9.0.82-jdk11-temurin base image
   # Includes security hardening and health checks
   ```

3. Build the image (after you have the WAR file):
   ```bash
   docker build -t regapp:v1 .
   ```

4. Run container:
   ```bash
   docker run -d --name regapp-container -p 8085:8080 regapp:v1
   ```

5. Access: `http://<DOCKER-HOST-PUBLIC-IP>:8085/webapp/`

**✅ Verification:** You can access the Tomcat server without 404 errors.

---

## Phase 5: Integrate Docker with Jenkins

**Follow README Step 5** to:

### 5.1 Create Docker Admin User

On Docker host:
```bash
sudo useradd dockeradmin
sudo passwd dockeradmin  # Set a strong password
sudo usermod -aG docker dockeradmin
```

### 5.2 Enable Password Authentication

```bash
sudo vi /etc/ssh/sshd_config
```

Find and update:
```
PasswordAuthentication yes
```

Reload SSH:
```bash
sudo service sshd reload
```

Test login:
```bash
# From Jenkins server or local machine
ssh dockeradmin@<DOCKER-HOST-IP>
```

### 5.3 Configure Jenkins

1. Install "Publish Over SSH" plugin
2. Go to: Manage Jenkins → Configure System
3. Scroll to "Publish over SSH"
4. Add SSH Server:
   - **Name:** dockerhost
   - **Hostname:** (Docker host PRIVATE IP if same VPC, or PUBLIC IP)
   - **Username:** dockeradmin
   - **Password:** (the password you set)
   - Test Connection ✓

**🔒 Security Note:** For production, use SSH keys instead of passwords!

**✅ Verification:** Test connection is successful in Jenkins.

---

## Phase 6: Build and Deploy Pipeline

### Step 6A: Create Jenkins Job for Building

**Follow README Step 6**, but with updates:

1. **Create New Job:**
   - Job name: `BuildAndDeploy-Docker`
   - Type: Maven project
   - Copy from existing job (if any) or create new

2. **Source Code Management:**
   - Git URL: `https://github.com/lloyd-theophilus/DevOps-Projects.git`
   - Branch: `*/master`

3. **Build Configuration:**
   - Root POM: `DevOps-Project-05/hello-world/pom.xml`
   - Goals: `clean package`

4. **Post-Build Actions:**
   - Add: "Send build artifacts over SSH"
   - SSH Server: dockerhost
   - Source files: `DevOps-Project-05/hello-world/webapp/target/*.war`
   - Remove prefix: `DevOps-Project-05/hello-world/webapp/target`
   - Remote directory: `/opt/docker`

5. **Build Triggers:**
   - Enable: "Poll SCM"
   - Schedule: `H/5 * * * *` (every 5 minutes)

**✅ Verification:** Trigger build manually, check if WAR file appears in `/opt/docker` on Docker host.

---

### Step 6B: Automate Docker Build and Deploy

**Follow README Step 8**, with updated commands:

In Jenkins job configuration, under "Exec command" (after sending files):

```bash
cd /opt/docker;
docker build -t regapp:v1 .;
docker stop regapp-container 2>/dev/null || true;
docker rm regapp-container 2>/dev/null || true;
docker run -d --name regapp-container -p 8087:8080 regapp:v1
```

**📌 What This Does:**
1. Changes to Docker directory
2. Builds new Docker image with your WAR file
3. Stops old container (if exists)
4. Removes old container (if exists)
5. Starts new container on port 8087

**✅ Verification:** After build, container runs and app is accessible at `http://<DOCKER-HOST-IP>:8087/webapp/`

---

## 🧪 Testing Your Deployment

### Test 1: Manual Code Change

1. Make a change in GitHub (e.g., edit `index.jsp`)
2. Commit and push
3. Wait 5 minutes (or trigger build manually)
4. Jenkins should automatically build and deploy
5. Refresh browser to see changes

### Test 2: Form Submission

**📌 New Feature:** The project now includes a Java Servlet backend!

1. Navigate to `http://<DOCKER-HOST-IP>:8087/webapp/`
2. Fill out the registration form
3. Click "Register"
4. You should see a success page (no more PHP error!)

The servlet includes:
- Input validation (email, mobile, password strength)
- XSS protection
- HTML response with registration details

---

## 🐳 Using Docker Compose (Local Development)

For local testing, use the included `docker-compose.yml`:

```bash
cd hello-world
docker-compose up -d
```

Access at: `http://localhost:8080/webapp/`

Stop with:
```bash
docker-compose down
```

---

## 🔄 Optional: Jenkins Pipeline as Code

The project now includes a `Jenkinsfile` for advanced users:

**Benefits:**
- Version-controlled pipeline
- Parameterized builds
- Parallel testing
- Kubernetes deployment option
- Automatic cleanup

**To Use:**

1. Create new Jenkins job: "Pipeline" type
2. Pipeline definition: "Pipeline script from SCM"
3. SCM: Git
4. Repository URL: Your repo
5. Script Path: `DevOps-Project-05/hello-world/Jenkinsfile`

**Parameters Available:**
- `DEPLOY_ENV`: dev/staging/production
- `RUN_TESTS`: Enable/disable tests
- `DEPLOY_TO_K8S`: Deploy to Kubernetes
- `DOCKER_PORT`: Custom port mapping

---

## ☸️ Kubernetes Deployment (Advanced)

The project includes updated Kubernetes manifests with:
- Health checks (liveness/readiness probes)
- Resource limits (CPU/Memory)
- Rolling update strategy
- LoadBalancer service

**To Deploy:**

```bash
# Update image in regapp-deploy.yml first
kubectl apply -f hello-world/regapp-deploy.yml
kubectl apply -f hello-world/regapp-service.yml

# Check status
kubectl get deployments
kubectl get pods
kubectl get svc
```

---

## 🎓 What You've Learned

By following this guide, you've implemented:

✅ **CI/CD Pipeline:** Automated build and deployment  
✅ **Infrastructure:** Jenkins server + Docker host on AWS  
✅ **Integration:** Git → Jenkins → Maven → Docker  
✅ **Containerization:** Docker images and containers  
✅ **Automation:** Triggered builds on code commit  
✅ **Modern Stack:** Java 11, Maven 3.9, Tomcat 9  

---

## 🐛 Troubleshooting

### Issue: Maven Build Fails

**Check:**
- Java version: `java -version` (should be 11)
- Maven version: `mvn -version` (should be 3.9+)
- POM file path in Jenkins job is correct

### Issue: Docker Build Fails

**Check:**
- WAR file exists in `/opt/docker`
- Dockerfile exists in `/opt/docker`
- Docker daemon is running: `sudo systemctl status docker`
- User has Docker permissions: `groups dockeradmin`

### Issue: Container Not Accessible

**Check:**
- Container is running: `docker ps`
- Port is exposed in security group
- Check logs: `docker logs regapp-container`
- Health check: `docker exec regapp-container curl localhost:8080`

### Issue: Jenkins Can't Connect to Docker Host

**Check:**
- SSH password authentication enabled
- Security group allows port 22
- Test SSH manually: `ssh dockeradmin@<host>`
- Check Jenkins logs for detailed error

### Issue: Application Shows 404

**Check:**
- WAR file name (should be `webapp.war`)
- Check inside container: `docker exec -it regapp-container ls /usr/local/tomcat/webapps/`
- Check Tomcat logs: `docker logs regapp-container`

---

## 📚 Additional Resources

### Project Files Reference

| File | Purpose |
|------|---------|
| `pom.xml` | Maven build configuration (Java 11) |
| `Dockerfile` | Container image definition (Tomcat 9 + JDK 11) |
| `Jenkinsfile` | Pipeline as code (optional advanced usage) |
| `regapp-deploy.yml` | Kubernetes deployment manifest |
| `regapp-service.yml` | Kubernetes service manifest |
| `docker-compose.yml` | Local development setup |
| `RegistrationServlet.java` | Backend form handler |

### Key Improvements Made

1. **Java 11:** Modern LTS version (from Java 1.7)
2. **Security:** Non-root Docker user, input validation
3. **Stability:** Versioned dependencies, health checks
4. **Production-ready:** Resource limits, proper monitoring
5. **Complete:** Working form backend (no more PHP error)

---

## 💡 Next Steps

1. **Add Monitoring:** Integrate Prometheus + Grafana
2. **Add Logging:** Set up ELK stack
3. **Security Scanning:** Add Trivy or Anchore
4. **Secrets Management:** Use AWS Secrets Manager
5. **Infrastructure as Code:** Terraform for AWS resources
6. **Multi-environment:** Separate dev/staging/prod pipelines

---

## 🤝 Getting Help

If you encounter issues:

1. Check the troubleshooting section above
2. Review Jenkins console output for build errors
3. Check Docker logs: `docker logs <container-name>`
4. Verify all prerequisites are met
5. Compare your setup with the README tutorial

---

## 📝 Summary

This project demonstrates a **complete CI/CD pipeline** from code commit to production deployment. You're building real DevOps skills by:

- Setting up and configuring Jenkins
- Integrating multiple tools (Git, Maven, Docker)
- Automating build and deployment
- Working with containers and cloud infrastructure
- Following modern best practices

**Keep learning and experimenting! 🚀**

---

**Last Updated:** December 11, 2025  
**Project Repository:** https://github.com/lloyd-theophilus/DevOps-Projects
