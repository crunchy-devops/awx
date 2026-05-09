# AWX Ansible Manager - JetBrains Plugin

A JetBrains IDE plugin for managing AWX (Ansible Automation Platform) directly from IntelliJ IDEA, 
PyCharm, WebStorm, and other JetBrains IDEs.

## Features

### Core
- **AWX Connection Manager** - Configure AWX host, API token, SSL verification
- **Tool Window** - Tree view of all AWX resources (Jobs, Templates, Inventories, Credentials, Projects)
- **Menu Integration** - Full menu under Tools > AWX Manager

### Job Management
- List recent jobs with status
- Launch jobs from templates (with extra variables support)
- Cancel and relaunch jobs
- View job stdout output

### Template Management
- List and browse job templates
- List workflow templates
- Launch templates with one click

### Inventory Management
- Browse inventories with host/group counts
- View inventory hosts and groups
- Drill-down into inventory details

### Credential Management
- List all credentials
- Create new credentials with type-aware input forms
- Support for all AWX credential types (Machine, SCM, Cloud, etc.)

### Monitoring (Grafana)
- Configure Grafana connection in settings
- Grafana URL and API key management

## AWX REST API Endpoints Used

The plugin communicates with AWX via its REST API v2. Key endpoints:

| Feature | Endpoint | Method |
|---------|----------|--------|
| Test connection | `/api/v2/ping/` | GET |
| List jobs | `/api/v2/jobs/` | GET |
| Job details | `/api/v2/jobs/{id}/` | GET |
| Job stdout | `/api/v2/jobs/{id}/stdout/` | GET |
| Cancel job | `/api/v2/jobs/{id}/cancel/` | POST |
| Relaunch job | `/api/v2/jobs/{id}/relaunch/` | POST |
| List job templates | `/api/v2/job_templates/` | GET |
| Launch job template | `/api/v2/job_templates/{id}/launch/` | POST |
| List workflow templates | `/api/v2/workflow_job_templates/` | GET |
| Launch workflow | `/api/v2/workflow_job_templates/{id}/launch/` | POST |
| List inventories | `/api/v2/inventories/` | GET |
| Inventory hosts | `/api/v2/inventories/{id}/hosts/` | GET |
| Inventory groups | `/api/v2/inventories/{id}/groups/` | GET |
| List credentials | `/api/v2/credentials/` | GET |
| Create credential | `/api/v2/credentials/` | POST |
| Delete credential | `/api/v2/credentials/{id}/` | DELETE |
| Credential types | `/api/v2/credential_types/` | GET |
| List projects | `/api/v2/projects/` | GET |

## Installation

### From Source
```bash
cd awx-jetbrains-plugin
./gradlew build
```

The plugin ZIP will be at `build/distributions/awx-jetbrains-plugin-0.1.0.zip`.

Install via: **Settings > Plugins > Install Plugin from Disk...**

## Configuration

1. Open **Settings > Tools > AWX Manager**
2. Enter your AWX URL (e.g., `https://awx.example.com`)
3. Enter your AWX API Token (generate at AWX > Users > Tokens)
4. Optionally configure Grafana URL and API key
5. Click **Apply**

## Usage

- Open the **AWX Manager** tool window (left sidebar)
- Click **Connect** to test and load data
- Double-click any item to see details
- Use **Tools > AWX Manager** menu for quick actions

## Tech Stack

- **Language:** Kotlin
- **Build:** Gradle with IntelliJ Platform Plugin
- **HTTP Client:** OkHttp 4.12
- **JSON:** Gson 2.10.1
- **Target:** IntelliJ Platform 2023.3+ (build 233-243.*)

## Project Structure

```
awx-jetbrains-plugin/
  src/main/kotlin/com/crunchydevops/awx/
    actions/          # Menu actions (List, Launch, Create, etc.)
    api/              # AWX REST API client (OkHttp-based)
    config/           # Settings state & configurable UI
    icons/            # Plugin icons
    model/            # Data models (Job, Template, Inventory, Credential, etc.)
    toolwindow/       # Tool window factory & panel
  src/main/resources/
    META-INF/plugin.xml   # Plugin descriptor
    icons/awx.svg         # Plugin icon
```
