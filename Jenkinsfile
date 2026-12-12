pipeline {
    agent any
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        skipStagesAfterUnstable()
    }
    triggers { githubPush() }
    environment {
        DOCKERHUB_USER = 'YOUR_DOCKERHUB_USERNAME'
        KUBECONFIG = '/var/lib/jenkins/.kube/config'
        DOCKER_CONFIG = "${WORKSPACE}/.docker-ci"
    }
    stages {
        stage('Git Checkout') {
            steps {
                git branch: 'main', credentialsId: 'github-credentials',
                    url: 'https://github.com/clouddevopstrainer/jen2026.git'
            }
        }
        stage('Verify Tools') {
            steps {
                sh 'git --version; java -version; mvn -version; docker version; kubectl get nodes'
            }
        }
        stage('Build and Test') {
            steps { sh 'mvn -B clean verify' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar -Dsonar.projectKey=cloudrise-bank -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml -Dsonar.qualitygate.wait=true -Dsonar.qualitygate.timeout=60'
                }
            }
        }
        stage('Quality Gate') {
            steps { echo 'Quality Gate PASSED - verified by SonarScanner' }
        }
        stage('Archive') {
            steps { archiveArtifacts artifacts: 'target/*.jar,target/site/jacoco/**', fingerprint: true }
        }
        stage('Docker Login') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials', usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')]) {
                    sh '''
                        set +x
                        mkdir -p "$DOCKER_CONFIG"
                        chmod 700 "$DOCKER_CONFIG"
                        printf '%s' "$DH_TOKEN" | docker login -u "$DH_USER" --password-stdin
                    '''
                }
            }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t "$DOCKERHUB_USER/cloudrise-bank:v$BUILD_NUMBER" .' }
        }
        stage('Docker Run and Test') {
            steps {
                sh '''
                    docker run -d --name "cloudrise-ci-$BUILD_NUMBER" -p 127.0.0.1::8081 "$DOCKERHUB_USER/cloudrise-bank:v$BUILD_NUMBER"
                    PORT=$(docker port "cloudrise-ci-$BUILD_NUMBER" 8081/tcp | cut -d: -f2)
                    curl --fail --retry 15 --retry-connrefused --retry-delay 2 --max-time 5 "http://127.0.0.1:$PORT/" -o target/smoke.html
                    grep -q '120,000' target/smoke.html
                '''
            }
            post { always { sh 'docker rm -f "cloudrise-ci-$BUILD_NUMBER" || true' } }
        }
        stage('Docker Push') {
            steps { sh 'docker push "$DOCKERHUB_USER/cloudrise-bank:v$BUILD_NUMBER"' }
        }
        stage('Kubernetes Deploy') {
            steps {
                sh '''
                    kubectl apply -f k8s/namespace.yaml
                    sed "s|IMAGE_PLACEHOLDER|$DOCKERHUB_USER/cloudrise-bank:v$BUILD_NUMBER|g" k8s/deployment.yaml | kubectl apply -f -
                    kubectl apply -f k8s/service.yaml
                    kubectl -n cloudrise rollout status deployment/cloudrise-bank --timeout=180s
                    kubectl -n cloudrise get pods,svc
                '''
            }
        }
    }
    post {
        success { echo 'CI/CD Successful!' }
        failure { echo 'CI/CD Failed - inspect console output.' }
        always { sh 'docker logout || true; rm -rf "$DOCKER_CONFIG"' }
    }
}
