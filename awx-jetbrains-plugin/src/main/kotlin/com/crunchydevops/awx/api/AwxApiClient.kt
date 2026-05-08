package com.crunchydevops.awx.api

import com.crunchydevops.awx.config.AwxSettingsState
import com.crunchydevops.awx.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class AwxApiClient {

    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun buildClient(): OkHttpClient {
        val settings = AwxSettingsState.getInstance().state
        val builder = OkHttpClient.Builder()
            .connectTimeout(settings.connectionTimeout.toLong(), TimeUnit.SECONDS)
            .readTimeout(settings.connectionTimeout.toLong(), TimeUnit.SECONDS)
            .writeTimeout(settings.connectionTimeout.toLong(), TimeUnit.SECONDS)

        if (!settings.verifySsl) {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())
            builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            builder.hostnameVerifier { _, _ -> true }
        }

        return builder.build()
    }

    private fun buildRequest(path: String): Request.Builder {
        val settings = AwxSettingsState.getInstance().state
        val url = "${settings.awxUrl}/api/v2$path"
        return Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer ${settings.token}")
            .addHeader("Content-Type", "application/json")
    }

    @Throws(IOException::class)
    private fun executeRequest(request: Request): String {
        val client = buildClient()
        val response = client.newCall(request).execute()
        val body = response.body?.string() ?: ""
        if (!response.isSuccessful) {
            throw IOException("AWX API error ${response.code}: $body")
        }
        return body
    }

    // --- Ping / Test Connection ---

    fun testConnection(): Boolean {
        val request = buildRequest("/ping/").get().build()
        return try {
            executeRequest(request)
            true
        } catch (e: Exception) {
            false
        }
    }

    // --- Jobs ---

    fun listJobs(pageSize: Int = 25): AwxPaginatedResponse<AwxJob> {
        val request = buildRequest("/jobs/?page_size=$pageSize&order_by=-id").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxJob>>() {}.type
        return gson.fromJson(body, type)
    }

    fun getJob(id: Long): AwxJob {
        val request = buildRequest("/jobs/$id/").get().build()
        return gson.fromJson(executeRequest(request), AwxJob::class.java)
    }

    fun getJobStdout(id: Long): String {
        val request = buildRequest("/jobs/$id/stdout/?format=txt").get().build()
        return executeRequest(request)
    }

    fun cancelJob(id: Long) {
        val request = buildRequest("/jobs/$id/cancel/")
            .post("{}".toRequestBody(jsonMediaType))
            .build()
        executeRequest(request)
    }

    fun relaunchJob(id: Long): AwxLaunchResponse {
        val request = buildRequest("/jobs/$id/relaunch/")
            .post("{}".toRequestBody(jsonMediaType))
            .build()
        return gson.fromJson(executeRequest(request), AwxLaunchResponse::class.java)
    }

    // --- Job Templates ---

    fun listJobTemplates(pageSize: Int = 50): AwxPaginatedResponse<AwxJobTemplate> {
        val request = buildRequest("/job_templates/?page_size=$pageSize&order_by=name").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxJobTemplate>>() {}.type
        return gson.fromJson(body, type)
    }

    fun getJobTemplate(id: Long): AwxJobTemplate {
        val request = buildRequest("/job_templates/$id/").get().build()
        return gson.fromJson(executeRequest(request), AwxJobTemplate::class.java)
    }

    fun launchJobTemplate(id: Long, extraVars: String? = null): AwxLaunchResponse {
        val jsonBody = if (extraVars != null) {
            """{"extra_vars": $extraVars}"""
        } else {
            "{}"
        }
        val request = buildRequest("/job_templates/$id/launch/")
            .post(jsonBody.toRequestBody(jsonMediaType))
            .build()
        return gson.fromJson(executeRequest(request), AwxLaunchResponse::class.java)
    }

    // --- Workflow Job Templates ---

    fun listWorkflowJobTemplates(pageSize: Int = 50): AwxPaginatedResponse<AwxWorkflowJobTemplate> {
        val request = buildRequest("/workflow_job_templates/?page_size=$pageSize&order_by=name").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxWorkflowJobTemplate>>() {}.type
        return gson.fromJson(body, type)
    }

    fun launchWorkflowJobTemplate(id: Long, extraVars: String? = null): AwxLaunchResponse {
        val jsonBody = if (extraVars != null) {
            """{"extra_vars": $extraVars}"""
        } else {
            "{}"
        }
        val request = buildRequest("/workflow_job_templates/$id/launch/")
            .post(jsonBody.toRequestBody(jsonMediaType))
            .build()
        return gson.fromJson(executeRequest(request), AwxLaunchResponse::class.java)
    }

    // --- Inventories ---

    fun listInventories(pageSize: Int = 50): AwxPaginatedResponse<AwxInventory> {
        val request = buildRequest("/inventories/?page_size=$pageSize&order_by=name").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxInventory>>() {}.type
        return gson.fromJson(body, type)
    }

    fun getInventory(id: Long): AwxInventory {
        val request = buildRequest("/inventories/$id/").get().build()
        return gson.fromJson(executeRequest(request), AwxInventory::class.java)
    }

    fun listInventoryHosts(inventoryId: Long, pageSize: Int = 100): AwxPaginatedResponse<AwxHost> {
        val request = buildRequest("/inventories/$inventoryId/hosts/?page_size=$pageSize").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxHost>>() {}.type
        return gson.fromJson(body, type)
    }

    fun listInventoryGroups(inventoryId: Long, pageSize: Int = 100): AwxPaginatedResponse<AwxGroup> {
        val request = buildRequest("/inventories/$inventoryId/groups/?page_size=$pageSize").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxGroup>>() {}.type
        return gson.fromJson(body, type)
    }

    // --- Credentials ---

    fun listCredentials(pageSize: Int = 50): AwxPaginatedResponse<AwxCredential> {
        val request = buildRequest("/credentials/?page_size=$pageSize&order_by=name").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxCredential>>() {}.type
        return gson.fromJson(body, type)
    }

    fun getCredential(id: Long): AwxCredential {
        val request = buildRequest("/credentials/$id/").get().build()
        return gson.fromJson(executeRequest(request), AwxCredential::class.java)
    }

    fun createCredential(name: String, credentialType: Long, organization: Long?, inputs: Map<String, Any>): AwxCredential {
        val payload = mutableMapOf<String, Any>(
            "name" to name,
            "credential_type" to credentialType,
            "inputs" to inputs
        )
        if (organization != null) {
            payload["organization"] = organization
        }
        val request = buildRequest("/credentials/")
            .post(gson.toJson(payload).toRequestBody(jsonMediaType))
            .build()
        return gson.fromJson(executeRequest(request), AwxCredential::class.java)
    }

    fun deleteCredential(id: Long) {
        val request = buildRequest("/credentials/$id/").delete().build()
        val client = buildClient()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful && response.code != 204) {
            throw IOException("AWX API error ${response.code}: ${response.body?.string()}")
        }
    }

    // --- Credential Types ---

    fun listCredentialTypes(pageSize: Int = 100): AwxPaginatedResponse<AwxCredentialType> {
        val request = buildRequest("/credential_types/?page_size=$pageSize&order_by=name").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxCredentialType>>() {}.type
        return gson.fromJson(body, type)
    }

    // --- Projects ---

    fun listProjects(pageSize: Int = 50): AwxPaginatedResponse<AwxProject> {
        val request = buildRequest("/projects/?page_size=$pageSize&order_by=name").get().build()
        val body = executeRequest(request)
        val type = object : TypeToken<AwxPaginatedResponse<AwxProject>>() {}.type
        return gson.fromJson(body, type)
    }
}
