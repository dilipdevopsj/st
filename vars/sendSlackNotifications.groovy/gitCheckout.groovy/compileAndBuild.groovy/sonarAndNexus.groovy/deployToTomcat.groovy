def call(String buildStatus = 'STARTED') {
    buildStatus = buildStatus ?: 'SUCCESS'

    def colorCode = '#FF0000'
    if (buildStatus == 'STARTED') colorCode = '#FFFF00'
    if (buildStatus == 'SUCCESS') colorCode = '#00FF00'

    slackSend(
        color: colorCode,
        message: "${buildStatus}: Job '${env.JOB_NAME} [${env.BUILD_NUMBER}]' (${env.BUILD_URL})",
        channel: '#jo'
    )
}
def call(String branch = 'dev', String repoUrl) {
    stage("Git Checkout") {
        echo "Checking out branch ${branch} from ${repoUrl}"
        git branch: branch, url: repoUrl
    }
}
def call(String mavenPath) {
    stage("Compile and Build") {
        parallel(
            Compile: {
                echo "Running Maven compile..."
                sh "${mavenPath} compile"
            },
            Package: {
                echo "Running Maven clean package..."
                sh "${mavenPath} clean package"
            }
        )
    }
}
def call(String mavenPath) {
    stage("SonarQube and Nexus") {
        parallel(
            SonarQube: {
                echo "Running SonarQube analysis..."
                sh "${mavenPath} sonar:sonar"
            },
            Nexus: {
                echo "Deploying to Nexus..."
                sh "${mavenPath} deploy"
            }
        )
    }
}
def call(String warFile = "target/maven-web-application.war",
         String tomcatUrl = "http://43.205.240.84:8080/manager/text/deploy",
         String path = "/maven-web-application") {

    stage("Deploy to Tomcat") {
        echo "Deploying WAR to Tomcat..."
        sh """
            curl -u sai:dd \
            --upload-file ${warFile} \
            "${tomcatUrl}?path=${path}&update=true"
        """
    }
}

