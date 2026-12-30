pipeline {
    agent any
    tools {
        jdk   'jdk-21'
        maven 'Maven3'
    }
    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }
    parameters {
        string(name: 'OWNER_ID', defaultValue: 'dev01', trim: true,
               description: 'Your ID')
        booleanParam(name: 'PUBLISH', defaultValue: false,
               description: 'Upload to JFrog')
        choice(name: 'TARGET_ENV', choices: ['dev', 'qa'],
               description: 'Intended environment')
        text(name: 'RELEASE_NOTES', defaultValue: 'Initial build',
               description: 'What changed')
    }
    environment {
        APP_NAME    = 'shreyamendu_order-billing'
        VERSION     = "1.0.${env.BUILD_NUMBER}"
        JFROG_URL   = 'https://18.61.0.114/artifactory'
        JFROG_REPO  = 'libs-snapshot-local'
        SONAR_ORGANIZATION = 'shreyamendu'
        REPO        = credentials('variableJfrog')   // gives REPO_USR, REPO_PSW
    }
    stages {
        stage('Validate Inputs') {
            steps {
                script {
                    if (!(params.OWNER_ID ==~ /[a-z0-9-]+/)) {
                        error 'OWNER_ID: use small letters, numbers and - only'
                    }
                }
                echo "Building ${env.APP_NAME} ${env.VERSION}"
            }
        }
        stage('Git Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Maven Compile') {
            steps {
                sh 'mvn -B versions:set -DnewVersion="$VERSION" -DgenerateBackupPoms=false'
                sh 'mvn -B clean compile'
            }
        }
        stage('JUnit Test') {
            steps {
                sh 'mvn -B verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/TEST-*.xml'
                }
            }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQubeServer') {
                    sh '''
                    mvn -B sonar:sonar \
                    -Dsonar.projectKey="$APP_NAME" \
                    -Dsonar.organization="$SONAR_ORGANIZATION"
                '''
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Publish to JFrog') {
            when {
                expression { params.PUBLISH }
            }
            steps {
                writeFile file: 'target/release-notes.txt',
                    text: "${env.VERSION} by ${params.OWNER_ID} for ${params.TARGET_ENV}\n${params.RELEASE_NOTES}\n"
                sh 'mvn -B -s settings.xml deploy -DskipTests -Djfrog.url="$JFROG_URL" -Djfrog.repo="$JFROG_REPO"'
                archiveArtifacts artifacts: 'target/release-notes.txt'
            }
        }
    }
    post {
        success {
            archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
        }
        failure {
            echo "Failed. Read the log: ${env.BUILD_URL}console"
        }
    }
}
