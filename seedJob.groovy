import groovy.json.JsonSlurper

// Read the JSON file
def jsonFile = new File(workspace, 'serviceConfig.json')  // Assuming the file is located in the workspace
def jsonSlurper = new JsonSlurper()
def services = jsonSlurper.parse(jsonFile)

// Iterate over the services and create pipeline jobs
services.each { service ->
    pipelineJob(service.name) {
        definition {
            cps {
                script(readFileFromWorkspace('pipelineTemplate.groovy'))  // Reads the pipeline template
                sandbox()
            }
        }
        parameters {
            stringParam('releaseBranch', 'ReleaseBranch', 'Branch to build for the service')
        }
    }
}