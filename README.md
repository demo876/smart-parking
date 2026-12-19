# Smart Parking Management System – DevOps ABA

A full-stack parking management demo built with Java 17, Maven, Spring Boot, HTML/CSS/JavaScript and H2. It has 12 parking spaces, booking and release operations, Selenium + TestNG browser tests, a Jenkins pipeline, SonarQube analysis and Docker packaging.

## Requirements

- JDK 17
- Maven 3.9+
- Google Chrome installed on the machine running Selenium tests
- Git
- Jenkins with Pipeline, Git, SonarQube Scanner and Credentials plugins
- SonarQube available to Jenkins at `http://localhost:9000`
- Docker Desktop and a Docker Hub account

## 1. Run locally

Open Command Prompt in the extracted project folder:

```bat
mvn clean verify
```

This command compiles the project, starts the Spring Boot app for the TestNG suite and runs the Selenium browser tests in headless Chrome. Chrome must be installed; Selenium Manager may download a compatible driver on first use, so internet access may be required.

Then run the application:

```bat
mvn spring-boot:run
```

Open http://localhost:8080. Try booking a slot and releasing it. Stop the server with Ctrl+C.

## 2. Push to GitHub

Create an empty GitHub repository named `smart-parking-aba`, then run:

```bat
git init
git add .
git commit -m "Initial Smart Parking DevOps ABA project"
git branch -M main
git remote add origin https://github.com/YOUR_GITHUB_USERNAME/smart-parking-aba.git
git push -u origin main
```

Replace the placeholder with your GitHub username and repository URL.

## 3. Configure Jenkins

1. Open Jenkins → New Item → Pipeline. Name it `SmartParking-ABA`.
2. Under Build Triggers, tick **GitHub hook trigger for GITScm polling**.
3. Under Pipeline, select **Pipeline script from SCM**; SCM Git; add your repository URL; branch `*/main`; script path `Jenkinsfile`.
4. Under Manage Jenkins → Tools, configure JDK named `jdk17` and Maven named `maven3`. These names must match the Jenkinsfile.
5. Under Manage Jenkins → System, configure a SonarQube server named exactly `SonarQube-Local`, URL `http://localhost:9000`, and its authentication token.
6. Add a Jenkins **Secret text** credential with ID `sonar-token` containing your SonarQube user token.
7. Add a **Username with password** credential with ID `dockerhub-credentials`, using your Docker Hub username and access token/password.
8. In Jenkinsfile, replace `YOUR_DOCKERHUB_USERNAME` with your Docker Hub username and commit/push the change.

## 4. Configure GitHub webhook

1. In GitHub repository → Settings → Webhooks → Add webhook.
2. Payload URL: `http://YOUR-REACHABLE-JENKINS-HOST:8081/github-webhook/` (adjust port and host to your Jenkins setup).
3. Content type: `application/json`; select **Just the push event**.
4. GitHub's servers cannot reach `localhost`. For a laptop demo, use a permitted public tunnel or reachable hosted Jenkins. Secure Jenkins before exposing it publicly.
5. Push a small change to GitHub and confirm Jenkins starts a new build automatically.

## 5. SonarQube

The Maven project key is `smart-parking-aba` in `pom.xml`. Ensure the SonarQube server is running and accessible from the Jenkins agent. The pipeline runs analysis after Selenium tests pass. Open the project in SonarQube to inspect code smells, bugs, vulnerabilities and quality gate results. Never commit tokens to GitHub.

## 6. Docker image

After a successful pipeline, verify the image in Docker Desktop or run:

```bat
docker images
docker pull YOUR_DOCKERHUB_USERNAME/smart-parking-aba:latest
docker run -d --name smart-parking-demo -p 8082:8080 YOUR_DOCKERHUB_USERNAME/smart-parking-aba:latest
```

Open http://localhost:8082. Stop and remove the container:

```bat
docker stop smart-parking-demo
docker rm smart-parking-demo
```

## Features and sample Selenium tests

- Dashboard shows 12 slots initially.
- Book the first available slot with owner and vehicle details.
- Availability count decreases after booking.
- Release an occupied slot and availability increases.
- TestNG runs browser tests using Selenium WebDriver.

## Notes

- H2 is an in-memory database; data resets when the application restarts. This is intentional for a classroom demo.
- Jenkinsfile uses Windows `bat` steps, suitable for your Windows Jenkins agent. Convert them to `sh` if using Linux.
- The webhook needs a network-reachable Jenkins endpoint. A `localhost` URL will not work as a GitHub webhook target.
- The project uses Java 17. Configure the Jenkins agent and Maven tool accordingly.
