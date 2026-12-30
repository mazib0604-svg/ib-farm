package com.ibfarm.app

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class FarmInfo(
    val id: String,
    val name: String
)

data class CoopInfo(
    val id: String,
    val name: String,
    val description: String,
    val coopType: String = "",
    val capacity: Int? = null
)
data class BreederInfo(
    val id: String,
    val farmId: String,
    val coopId: String?,
    val code: String,
    val name: String,
    val breed: String,
    val sex: String,
    val hatchDate: String?,
    val entryDate: String,
    val status: String,
    val notes: String
)

object FarmRepository {

    suspend fun createFarm(name: String): String {
        val result = SupabaseClient.client.postgrest.rpc(
            function = "create_farm",
            parameters = buildJsonObject {
                put("p_farm_name", name.trim())
            }
        )

        return result.data.trim('"')
    }

    suspend fun getMyFarms(): List<FarmInfo> {
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            ?: return emptyList()

        val membershipResult =
            SupabaseClient.client.postgrest["farm_members"].select {
                filter {
                    eq("user_id", userId)
                }
            }

        val memberships =
            kotlinx.serialization.json.Json.parseToJsonElement(
                membershipResult.data
            ).jsonArray

        val farms = mutableListOf<FarmInfo>()

        for (membership in memberships) {
            val farmId = membership.jsonObject["farm_id"]
                ?.jsonPrimitive?.content ?: continue

            val farmResult =
                SupabaseClient.client.postgrest["farms"].select {
                    filter {
                        eq("id", farmId)
                    }
                }

            val farm = kotlinx.serialization.json.Json
                .parseToJsonElement(farmResult.data)
                .jsonArray
                .firstOrNull() ?: continue

            val farmName = farm.jsonObject["name"]
                ?.jsonPrimitive?.content ?: "Peternakan"

            farms.add(
                FarmInfo(
                    id = farmId,
                    name = farmName
                )
            )
        }

        return farms
    }
suspend fun updateFarmName(
    farmId: String,
    newName: String
) {
    SupabaseClient.client.postgrest["farms"].update({
        set("name", newName.trim())
    }) {
        filter {
            eq("id", farmId)
        }
    }
}
suspend fun deleteFarm(farmId: String) {
    SupabaseClient.client.postgrest["farms"].delete {
        filter {
            eq("id", farmId)
        }
    }
}
suspend fun getBreeders(farmId: String): List<BreederInfo> {
    val result = SupabaseClient.client.postgrest["breeders"].select {
        filter {
            eq("farm_id", farmId)
            eq("status", "aktif")
        }
    }

    val items = kotlinx.serialization.json.Json
        .parseToJsonElement(result.data)
        .jsonArray

    return items.map { item ->
        BreederInfo(
            id = item.jsonObject["id"]?.jsonPrimitive?.content ?: "",
            farmId = item.jsonObject["farm_id"]?.jsonPrimitive?.content ?: "",
            coopId = item.jsonObject["coop_id"]?.jsonPrimitive?.content,
            code = item.jsonObject["code"]?.jsonPrimitive?.content ?: "",
            name = item.jsonObject["name"]?.jsonPrimitive?.content ?: "",
            breed = item.jsonObject["breed"]?.jsonPrimitive?.content ?: "",
            sex = item.jsonObject["sex"]?.jsonPrimitive?.content ?: "",
            hatchDate = item.jsonObject["hatch_date"]?.jsonPrimitive?.content,
            entryDate = item.jsonObject["entry_date"]?.jsonPrimitive?.content ?: "",
            status = item.jsonObject["status"]?.jsonPrimitive?.content ?: "",
            notes = item.jsonObject["notes"]?.jsonPrimitive?.content ?: ""
        )
    }
}
suspend fun createBreeder(
    farmId: String,
    coopId: String?,
    name: String,
    breed: String,
    sex: String,
    hatchDate: String?,
    entryDate: String,
    notes: String
) {
    SupabaseClient.client.postgrest["breeders"].insert(
        buildJsonObject {
            put("farm_id", farmId)

            if (coopId != null) {
                put("coop_id", coopId)
            }

            put("name", name.trim())
            put("breed", breed.trim())
            put("sex", sex.lowercase())
            put("entry_date", entryDate)

            if (hatchDate != null) {
                put("hatch_date", hatchDate)
            }

            put("notes", notes.trim())
            put("status", "aktif")
        }
    )
}
suspend fun getCoops(farmId: String): List<CoopInfo> {
    val result = SupabaseClient.client.postgrest["coops"].select {
        filter {
            eq("farm_id", farmId)
            eq("is_archived", false)
        }
    }

    val items = kotlinx.serialization.json.Json
        .parseToJsonElement(result.data)
        .jsonArray

    return items.map { item ->
       CoopInfo(
    id = item.jsonObject["id"]?.jsonPrimitive?.content ?: "",
    name = item.jsonObject["name"]?.jsonPrimitive?.content ?: "",
    description = item.jsonObject["description"]
        ?.jsonPrimitive?.content ?: "",
    coopType = item.jsonObject["coop_type"]
        ?.jsonPrimitive?.content ?: "",
    capacity = item.jsonObject["capacity"]
        ?.jsonPrimitive?.content?.toIntOrNull()
)
    }
}

suspend fun getArchivedCoops(farmId: String): List<CoopInfo> {
    val result = SupabaseClient.client.postgrest["coops"].select {
        filter {
            eq("farm_id", farmId)
            eq("is_archived", true)
        }
    }

    val items = kotlinx.serialization.json.Json
        .parseToJsonElement(result.data)
        .jsonArray

    return items.map { item ->
       CoopInfo(
    id = item.jsonObject["id"]?.jsonPrimitive?.content ?: "",
    name = item.jsonObject["name"]?.jsonPrimitive?.content ?: "",
    description = item.jsonObject["description"]
        ?.jsonPrimitive?.content ?: "",
    coopType = item.jsonObject["coop_type"]
        ?.jsonPrimitive?.content ?: "",
    capacity = item.jsonObject["capacity"]
        ?.jsonPrimitive?.content?.toIntOrNull()
)
    }
}

suspend fun createCoop(
    farmId: String,
    name: String,
    description: String,
    coopType: String = "",
    capacity: Int? = null
) {
    SupabaseClient.client.postgrest["coops"].insert(
        buildJsonObject {
            put("farm_id", farmId)
            put("name", name.trim())
            put("description", description.trim())
            put("coop_type", coopType.trim())

            if (capacity != null) {
                put("capacity", capacity)
            }
        }
    )
}
suspend fun updateCoop(
    coopId: String,
    name: String,
    description: String,
    coopType: String,
    capacity: Int?
) {
    SupabaseClient.client.postgrest["coops"].update({
        set("name", name.trim())
        set("description", description.trim())
        set("coop_type", coopType.trim())
        set("capacity", capacity)
    }) {
        filter {
            eq("id", coopId)
        }
    }
}
suspend fun archiveCoop(coopId: String) {
    SupabaseClient.client.postgrest["coops"].update({
        set("is_archived", true)
    }) {
        filter {
            eq("id", coopId)
        }
    }
}
suspend fun restoreCoop(coopId: String) {
    SupabaseClient.client.postgrest["coops"].update({
        set("is_archived", false)
    }) {
        filter {
            eq("id", coopId)
            eq("is_archived", true)
        }
    }
}

suspend fun deleteArchivedCoop(coopId: String) {
    SupabaseClient.client.postgrest["coops"].delete {
        filter {
            eq("id", coopId)
            eq("is_archived", true)
        }
    }
}

suspend fun getMyFarmId(): String? {
    return getMyFarms().firstOrNull()?.id
}
}
