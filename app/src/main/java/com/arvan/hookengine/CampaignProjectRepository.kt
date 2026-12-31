package com.arvan.hookengine

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small SQLite-backed local repository. No network or account is required.
 * A project is stored as one versioned JSON payload to keep the schema resilient
 * while the domain model evolves.
 */
class CampaignProjectRepository(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_PROJECTS (" +
                "$COL_ID TEXT PRIMARY KEY NOT NULL, " +
                "$COL_NAME TEXT NOT NULL, " +
                "$COL_UPDATED_AT INTEGER NOT NULL, " +
                "$COL_PAYLOAD TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Version 1 already stores a versioned payload; future migrations go here.
        }
    }

    fun save(project: CampaignProject) {
        val values = ContentValues().apply {
            put(COL_ID, project.id)
            put(COL_NAME, project.name)
            put(COL_UPDATED_AT, System.currentTimeMillis())
            put(COL_PAYLOAD, encode(project).toString())
        }
        val rowId = writableDatabase.insertWithOnConflict(
            TABLE_PROJECTS, null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
        check(rowId != -1L) { "Could not save campaign project: ${project.id}" }
    }

    fun get(id: String): CampaignProject? {
        readableDatabase.query(
            TABLE_PROJECTS, arrayOf(COL_PAYLOAD), "$COL_ID = ?",
            arrayOf(id), null, null, null
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return decode(JSONObject(cursor.getString(0)))
        }
    }

    fun getAll(): List<CampaignProject> {
        val projects = mutableListOf<CampaignProject>()
        readableDatabase.query(
            TABLE_PROJECTS, arrayOf(COL_PAYLOAD), null, null, null, null,
            "$COL_UPDATED_AT DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                projects += decode(JSONObject(cursor.getString(0)))
            }
        }
        return projects
    }

    fun delete(id: String): Boolean =
        writableDatabase.delete(TABLE_PROJECTS, "$COL_ID = ?", arrayOf(id)) > 0

    /**
     * Creates a portable, versioned JSON backup. The returned string can be
     * written to a user-selected document by a future UI layer.
     */
    fun exportBackupJson(): String {
        val projects = getAll()
        return JSONObject().apply {
            put("format", "arvan-campaign-backup")
            put("schemaVersion", BACKUP_SCHEMA_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("projects", JSONArray().apply {
                projects.forEach { put(encode(it)) }
            })
        }.toString(2)
    }

    /**
     * Validates the complete backup before touching the database, then applies
     * the import atomically. Existing IDs are replaced; unrelated projects are
     * retained unless replaceExisting is true.
     */
    fun restoreBackupJson(backupJson: String, replaceExisting: Boolean = false): Int {
        require(backupJson.isNotBlank()) { "Backup file is empty." }
        val root = try {
            JSONObject(backupJson)
        } catch (error: Exception) {
            throw IllegalArgumentException("Backup is not valid JSON.", error)
        }
        require(root.optString("format") == BACKUP_FORMAT) { "Unsupported backup format." }
        require(root.optInt("schemaVersion", -1) == BACKUP_SCHEMA_VERSION) {
            "Unsupported backup schema version."
        }
        val array = root.optJSONArray("projects")
            ?: throw IllegalArgumentException("Backup does not contain a projects array.")
        val decoded = (0 until array.length()).map { index ->
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("Backup project at index $index is invalid.")
            try {
                decode(item)
            } catch (error: Exception) {
                throw IllegalArgumentException("Backup project at index $index is invalid.", error)
            }
        }
        require(decoded.map { it.id }.toSet().size == decoded.size) {
            "Backup contains duplicate project IDs."
        }

        val db = writableDatabase
        db.beginTransaction()
        try {
            if (replaceExisting) db.delete(TABLE_PROJECTS, null, null)
            decoded.forEach { project ->
                val values = ContentValues().apply {
                    put(COL_ID, project.id)
                    put(COL_NAME, project.name)
                    put(COL_UPDATED_AT, System.currentTimeMillis())
                    put(COL_PAYLOAD, encode(project).toString())
                }
                val rowId = db.insertWithOnConflict(
                    TABLE_PROJECTS, null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
                check(rowId != -1L) { "Could not restore campaign project: ${project.id}" }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return decoded.size
    }

    private fun encode(project: CampaignProject) = JSONObject().apply {
        put("schemaVersion", 1)
        put("id", project.id)
        put("name", project.name)
        put("product", JSONObject().apply {
            put("name", project.product.name)
            put("description", project.product.description)
            put("features", strings(project.product.features))
            put("benefits", strings(project.product.benefits))
            put("priceDescription", project.product.priceDescription)
            put("positioning", project.product.positioning)
            put("differentiators", strings(project.product.differentiators))
        })
        put("avatars", JSONArray().apply {
            project.avatars.forEach { avatar ->
                put(JSONObject().apply {
                    put("id", avatar.id)
                    put("label", avatar.label)
                    put("context", avatar.context)
                    put("pains", strings(avatar.pains))
                    put("desires", strings(avatar.desires))
                    put("objections", strings(avatar.objections))
                    put("awarenessLevel", avatar.awarenessLevel.name)
                })
            }
        })
        put("goal", project.goal.name)
        put("durationDays", project.durationDays)
        put("evidence", JSONArray().apply {
            project.evidence.forEach { item ->
                put(JSONObject().apply {
                    put("title", item.title)
                    put("description", item.description)
                    put("evidenceType", item.evidenceType.name)
                    put("isVerified", item.isVerified)
                })
            }
        })
        put("constraints", strings(project.constraints))
    }

    private fun decode(json: JSONObject): CampaignProject {
        require(json.optInt("schemaVersion", -1) == PROJECT_SCHEMA_VERSION) {
            "Unsupported campaign project schema version."
        }
        val productJson = json.getJSONObject("product")
        val avatarsJson = json.getJSONArray("avatars")
        val evidenceJson = json.getJSONArray("evidence")
        val avatars = (0 until avatarsJson.length()).map { index ->
            val item = avatarsJson.getJSONObject(index)
            AvatarProfile(
                id = item.getString("id"),
                label = item.getString("label"),
                context = item.optString("context"),
                pains = readStrings(item.getJSONArray("pains")),
                desires = readStrings(item.getJSONArray("desires")),
                objections = readStrings(item.getJSONArray("objections")),
                awarenessLevel = enumValue(item.optString("awarenessLevel"))
            )
        }
        val evidence = (0 until evidenceJson.length()).map { index ->
            val item = evidenceJson.getJSONObject(index)
            CampaignEvidence(
                title = item.getString("title"),
                description = item.getString("description"),
                evidenceType = enumValue(item.optString("evidenceType")),
                isVerified = item.optBoolean("isVerified", false)
            )
        }
        return CampaignProject(
            id = json.getString("id"),
            name = json.getString("name"),
            product = ProductBrief(
                name = productJson.getString("name"),
                description = productJson.optString("description"),
                features = readStrings(productJson.getJSONArray("features")),
                benefits = readStrings(productJson.getJSONArray("benefits")),
                priceDescription = productJson.optString("priceDescription"),
                positioning = productJson.optString("positioning"),
                differentiators = readStrings(productJson.getJSONArray("differentiators"))
            ),
            avatars = avatars,
            goal = enumValue(json.getString("goal")),
            durationDays = json.getInt("durationDays"),
            evidence = evidence,
            constraints = readStrings(json.getJSONArray("constraints"))
        )
    }

    private fun strings(values: List<String>) = JSONArray().apply { values.forEach { put(it) } }

    private fun readStrings(values: JSONArray) =
        (0 until values.length()).map { values.getString(it) }

    private inline fun <reified T : Enum<T>> enumValue(value: String): T =
        enumValues<T>().firstOrNull { it.name == value }
            ?: throw IllegalArgumentException("Unsupported ${T::class.java.simpleName} value: $value")

    companion object {
        private const val BACKUP_FORMAT = "arvan-campaign-backup"
        private const val BACKUP_SCHEMA_VERSION = 1
        private const val DATABASE_NAME = "arvan_campaign_projects.db"
        private const val PROJECT_SCHEMA_VERSION = 1
        private const val DATABASE_VERSION = 1
        private const val TABLE_PROJECTS = "campaign_projects"
        private const val COL_ID = "project_id"
        private const val COL_NAME = "project_name"
        private const val COL_UPDATED_AT = "updated_at"
        private const val COL_PAYLOAD = "payload"
    }
}
