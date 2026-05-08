package com.crunchydevops.awx.model

import com.google.gson.annotations.SerializedName

data class AwxPaginatedResponse<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

data class AwxJob(
    val id: Long,
    val name: String,
    val status: String,
    val failed: Boolean,
    val started: String?,
    val finished: String?,
    val elapsed: Double?,
    @SerializedName("job_template") val jobTemplate: Long?,
    @SerializedName("launch_type") val launchType: String?,
    @SerializedName("job_type") val jobType: String?,
    val summary_fields: JobSummaryFields?
)

data class JobSummaryFields(
    val job_template: NamedReference?,
    val inventory: NamedReference?,
    val project: NamedReference?,
    val created_by: NamedReference?
)

data class NamedReference(
    val id: Long,
    val name: String
)

data class AwxJobTemplate(
    val id: Long,
    val name: String,
    val description: String?,
    @SerializedName("job_type") val jobType: String?,
    val inventory: Long?,
    val project: Long?,
    val playbook: String?,
    val status: String?,
    @SerializedName("last_job_run") val lastJobRun: String?,
    @SerializedName("ask_variables_on_launch") val askVariablesOnLaunch: Boolean?,
    @SerializedName("ask_inventory_on_launch") val askInventoryOnLaunch: Boolean?,
    @SerializedName("ask_credential_on_launch") val askCredentialOnLaunch: Boolean?,
    val summary_fields: TemplateSummaryFields?
)

data class TemplateSummaryFields(
    val inventory: NamedReference?,
    val project: NamedReference?,
    val last_job: JobReference?,
    val created_by: NamedReference?
)

data class JobReference(
    val id: Long,
    val name: String,
    val status: String?,
    val finished: String?
)

data class AwxWorkflowJobTemplate(
    val id: Long,
    val name: String,
    val description: String?,
    @SerializedName("last_job_run") val lastJobRun: String?,
    val status: String?,
    @SerializedName("ask_variables_on_launch") val askVariablesOnLaunch: Boolean?
)

data class AwxInventory(
    val id: Long,
    val name: String,
    val description: String?,
    val kind: String?,
    @SerializedName("total_hosts") val totalHosts: Int?,
    @SerializedName("hosts_with_active_failures") val hostsWithActiveFailures: Int?,
    @SerializedName("total_groups") val totalGroups: Int?,
    @SerializedName("has_inventory_sources") val hasInventorySources: Boolean?,
    val organization: Long?
)

data class AwxHost(
    val id: Long,
    val name: String,
    val description: String?,
    val inventory: Long,
    val enabled: Boolean?,
    val variables: String?
)

data class AwxGroup(
    val id: Long,
    val name: String,
    val description: String?,
    val inventory: Long,
    val variables: String?,
    @SerializedName("total_hosts") val totalHosts: Int?,
    @SerializedName("total_groups") val totalGroups: Int?
)

data class AwxCredential(
    val id: Long,
    val name: String,
    val description: String?,
    @SerializedName("credential_type") val credentialType: Long,
    val organization: Long?,
    val inputs: Map<String, Any>?
)

data class AwxCredentialType(
    val id: Long,
    val name: String,
    val description: String?,
    val kind: String,
    val managed: Boolean?,
    val inputs: CredentialTypeInputs?
)

data class CredentialTypeInputs(
    val fields: List<CredentialField>?
)

data class CredentialField(
    val id: String,
    val label: String,
    val type: String?,
    val secret: Boolean?,
    val help_text: String?
)

data class AwxProject(
    val id: Long,
    val name: String,
    val description: String?,
    val status: String?,
    @SerializedName("scm_type") val scmType: String?,
    @SerializedName("scm_url") val scmUrl: String?
)

data class AwxLaunchResponse(
    val job: Long?,
    @SerializedName("workflow_job") val workflowJob: Long?,
    val id: Long?
)
