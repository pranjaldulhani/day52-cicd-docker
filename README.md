# Day 52: CI/CD with GitHub Actions and Docker Hub

![CI-CD](https://github.com/pranjaldulhani/day52-cicd-docker/actions/workflows/ci-cd.yml/badge.svg)

Spring Boot Item CRUD API with JWT authentication, built, tested and pushed to Docker Hub automatically on every push to main.

## Pipeline
1. **build**: runs tests and packages the JAR (`mvn clean package`), with Maven dependencies cached
2. **docker-build**: creates the Docker image from the JAR
3. **docker-push**: pushes the image to Docker Hub

## Secrets used
`DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`

## Run the image
    docker run -p 8080:8080 pranjaldulhani/item-service:latest

## API
| Method | URL | Access |
|---|---|---|
| POST | /auth/login | public |
| GET, POST, PUT | /api/items | USER, ADMIN |
| DELETE | /api/items/{id} | ADMIN |

Demo users: `user/user123`, `admin/admin123`

## Screenshots
![GitHub Actions Success](screenshots/github-actions-success.png)
