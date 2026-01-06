def services = readJSON file: 'serviceConfig.json'

pipeline {
  agent {
    kubernetes {
      defaultContainer 'jnlp'
      yaml """
      apiVersion: v1
      kind: Pod
      metadata:
      spec:
        containers:
        - name: maven
          image: 997898524594.dkr.ecr.ap-south-1.amazonaws.com/jg-java-base:maven-3.8.3-openjdk-17-2
          command:
          - cat
          tty: true
        - name: docker
          image: 997898524594.dkr.ecr.ap-south-1.amazonaws.com/devopsimages:moby_buildkit-v0.12.3_3
          securityContext:
            privileged: true
      """
    }
  }

  stages {
    stage('Process Services') {
      steps {
        script {
          // Loop through each service in the array
          services.each { service ->
            echo "Processing service: ${service.name}"
            
            // Git clone for each service
            git branch: "${params.releaseBranch}", credentialsId: 'jenkins', poll: false, url: service.serviceRepo
            
            // Perform actions for each service (e.g., Maven build, Docker build)
            stage("Maven Build - ${service.name}") {
              container('maven') {
                sh 'mvn package -Dmaven.test.skip=true'
              }
            }

            stage("Build and Push Docker Image - ${service.name}") {
              container('docker') {
                sh """
                  commitId=\$(git log --pretty=oneline | awk '{print \$1}' | head -n 1 | tr -d '\\n')
                  updated_branch=\$(echo ${params.releaseBranch} | sed 's/\\//-/g')
                  
                  buildctl build --frontend dockerfile.v0 --local context=. --local dockerfile=. \
                    --output type=image,name=${service.ecrIdnp}.dkr.ecr.ap-south-1.amazonaws.com/${service.name}:\${updated_branch}-\${commitId},push=true

                  if [[ ${params.releaseBranch} == "ReleaseBranch" ]]; then
                    buildctl build --frontend dockerfile.v0 --local context=. --local dockerfile=. \
                      --output type=image,name=${service.ecrId}.dkr.ecr.ap-south-1.amazonaws.com/${service.name}:\${updated_branch}-\${commitId},push=true
                  fi
                """
              }
            }
          }
        }
      }
    }
  }
}