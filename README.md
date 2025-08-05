

# Hackathon 2025

### Mission 1

my task in this project is to setup the NASA MCP server, in order to get context to the LLLM model


### Set up 
run MCP server
`
source $home/hackathon2025/secrets.sh
npx -y supergateway --stdio "env NASA_API_KEY=$NASA_KEY npx -y @programcomputer/nasa-mcp-server@latest"

`

Authenticate with GCP

`
gcloud config set project hackathon2025-540 &&
gcloud auth application-default login mikew670@gmail.com 

`


