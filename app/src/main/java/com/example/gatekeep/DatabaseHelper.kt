package com.example.gatekeep

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "gatekeep.db"
        private const val DATABASE_VERSION = 2

        // Table Names
        const val TABLE_USERS = "Users"
        const val TABLE_BLOCKS = "Blocks"
        const val TABLE_FLATS = "Flats"
        const val TABLE_SECURITY_ASSIGNMENTS = "SecurityAssignments"
        const val TABLE_VISITOR_REQUESTS = "VisitorRequests"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        // Guard against stale database schemas on test devices
        try {
            val cursor = db.rawQuery("PRAGMA table_info($TABLE_USERS)", null)
            var hasContact = false
            cursor.use { c ->
                val nameColIndex = c.getColumnIndex("name")
                if (nameColIndex != -1) {
                    while (c.moveToNext()) {
                        if (c.getString(nameColIndex) == "contact") {
                            hasContact = true
                            break
                        }
                    }
                }
            }
            if (!hasContact) {
                db.execSQL("DROP TABLE IF EXISTS $TABLE_VISITOR_REQUESTS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_SECURITY_ASSIGNMENTS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_FLATS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_BLOCKS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
                onCreate(db)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Users Table
        val createUsers = """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL,
                contact TEXT NOT NULL,
                is_active INTEGER DEFAULT 1
            );
        """.trimIndent()

        // Blocks Table
        val createBlocks = """
            CREATE TABLE IF NOT EXISTS $TABLE_BLOCKS (
                block_id INTEGER PRIMARY KEY AUTOINCREMENT,
                block_name TEXT UNIQUE NOT NULL
            );
        """.trimIndent()

        // Flats Table
        val createFlats = """
            CREATE TABLE IF NOT EXISTS $TABLE_FLATS (
                flat_id INTEGER PRIMARY KEY AUTOINCREMENT,
                flat_number TEXT NOT NULL,
                block_id INTEGER NOT NULL,
                homeowner_id INTEGER NOT NULL,
                FOREIGN KEY(block_id) REFERENCES $TABLE_BLOCKS(block_id) ON DELETE CASCADE,
                FOREIGN KEY(homeowner_id) REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                UNIQUE(flat_number, block_id)
            );
        """.trimIndent()

        // Security Assignments Table
        val createAssignments = """
            CREATE TABLE IF NOT EXISTS $TABLE_SECURITY_ASSIGNMENTS (
                assignment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                guard_id INTEGER NOT NULL,
                block_id INTEGER NOT NULL,
                assigned_date TEXT NOT NULL,
                FOREIGN KEY(guard_id) REFERENCES $TABLE_USERS(user_id) ON DELETE CASCADE,
                FOREIGN KEY(block_id) REFERENCES $TABLE_BLOCKS(block_id) ON DELETE CASCADE,
                UNIQUE(guard_id, assigned_date)
            );
        """.trimIndent()

        // Visitor Requests Table
        val createRequests = """
            CREATE TABLE IF NOT EXISTS $TABLE_VISITOR_REQUESTS (
                request_id INTEGER PRIMARY KEY AUTOINCREMENT,
                visitor_name TEXT NOT NULL,
                visitor_contact TEXT NOT NULL,
                purpose TEXT NOT NULL,
                remarks TEXT,
                flat_id INTEGER NOT NULL,
                block_id INTEGER NOT NULL,
                guard_id INTEGER NOT NULL,
                homeowner_id INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'PENDING',
                request_timestamp TEXT NOT NULL,
                response_timestamp TEXT,
                FOREIGN KEY(flat_id) REFERENCES $TABLE_FLATS(flat_id),
                FOREIGN KEY(block_id) REFERENCES $TABLE_BLOCKS(block_id),
                FOREIGN KEY(guard_id) REFERENCES $TABLE_USERS(user_id),
                FOREIGN KEY(homeowner_id) REFERENCES $TABLE_USERS(user_id)
            );
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createBlocks)
        db.execSQL(createFlats)
        db.execSQL(createAssignments)
        db.execSQL(createRequests)

        // Seed Sample Data
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VISITOR_REQUESTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SECURITY_ASSIGNMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FLATS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BLOCKS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())

        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val nowStr = timeFormat.format(Date())

        // 1. Seed Admin
        val adminHash = PasswordUtils.hashPassword("admin123")
        val adminId = insertUser(db, "System Admin", "admin@gatekeep.com", adminHash, "ADMIN", "9998887770", 1)

        // 2. Seed Security Guards
        val guardHash = PasswordUtils.hashPassword("guard123")
        val guard1Id = insertUser(db, "John Security", "guard1@gatekeep.com", guardHash, "SECURITY", "9876543210", 1)
        val guard2Id = insertUser(db, "Mike Security", "guard2@gatekeep.com", guardHash, "SECURITY", "9876543211", 1)

        // 3. Seed Homeowners
        val homeHash = PasswordUtils.hashPassword("home123")
        val home1Id = insertUser(db, "Alice Smith", "homeowner1@gatekeep.com", homeHash, "HOMEOWNER", "9123456789", 1)
        val home2Id = insertUser(db, "Bob Johnson", "homeowner2@gatekeep.com", homeHash, "HOMEOWNER", "9123456790", 1)

        // 4. Seed Blocks
        val blockAId = insertBlock(db, "Block A")
        val blockBId = insertBlock(db, "Block B")
        val blockCId = insertBlock(db, "Block C")

        // 5. Seed Flats
        val flat101Id = insertFlat(db, "101", blockAId, home1Id)
        val flat102Id = insertFlat(db, "102", blockAId, home2Id)
        val flat201Id = insertFlat(db, "201", blockBId, home2Id)

        // 6. Seed Assignments for Today
        if (guard1Id != -1L && blockAId != -1L) {
            insertAssignment(db, guard1Id, blockAId, todayStr)
        }
        if (guard2Id != -1L && blockBId != -1L) {
            insertAssignment(db, guard2Id, blockBId, todayStr)
        }

        // 7. Seed Sample Visitor Request
        if (flat101Id != -1L && blockAId != -1L && guard1Id != -1L && home1Id != -1L) {
            val values = ContentValues().apply {
                put("visitor_name", "David Courier")
                put("visitor_contact", "9898989898")
                put("purpose", "Package Delivery")
                put("remarks", "Amazon Package")
                put("flat_id", flat101Id)
                put("block_id", blockAId)
                put("guard_id", guard1Id)
                put("homeowner_id", home1Id)
                put("status", "PENDING")
                put("request_timestamp", nowStr)
            }
            db.insert(TABLE_VISITOR_REQUESTS, null, values)
        }
    }

    private fun insertUser(db: SQLiteDatabase, name: String, email: String, hash: String, role: String, contact: String, isActive: Int): Long {
        val cv = ContentValues().apply {
            put("name", name)
            put("email", email.lowercase().trim())
            put("password_hash", hash)
            put("role", role)
            put("contact", contact)
            put("is_active", isActive)
        }
        return db.insert(TABLE_USERS, null, cv)
    }

    private fun insertBlock(db: SQLiteDatabase, name: String): Long {
        val cv = ContentValues().apply {
            put("block_name", name.trim())
        }
        return db.insert(TABLE_BLOCKS, null, cv)
    }

    private fun insertFlat(db: SQLiteDatabase, number: String, blockId: Long, homeownerId: Long): Long {
        val cv = ContentValues().apply {
            put("flat_number", number.trim())
            put("block_id", blockId)
            put("homeowner_id", homeownerId)
        }
        return db.insert(TABLE_FLATS, null, cv)
    }

    private fun insertAssignment(db: SQLiteDatabase, guardId: Long, blockId: Long, date: String): Long {
        val cv = ContentValues().apply {
            put("guard_id", guardId)
            put("block_id", blockId)
            put("assigned_date", date)
        }
        return db.insert(TABLE_SECURITY_ASSIGNMENTS, null, cv)
    }

    // --- USER METHODS ---

    fun loginUser(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE email = ?",
            arrayOf(email.lowercase().trim())
        )
        cursor.use { c ->
            if (c.moveToFirst()) {
                val storedHash = c.getString(c.getColumnIndexOrThrow("password_hash"))
                if (PasswordUtils.verifyPassword(password, storedHash)) {
                    val contactCol = c.getColumnIndex("contact")
                    val contactVal = if (contactCol != -1 && !c.isNull(contactCol)) c.getString(contactCol) else ""
                    val isActiveCol = c.getColumnIndex("is_active")
                    val isActiveVal = if (isActiveCol != -1) c.getInt(isActiveCol) == 1 else true

                    return User(
                        userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        email = c.getString(c.getColumnIndexOrThrow("email")),
                        passwordHash = storedHash,
                        role = c.getString(c.getColumnIndexOrThrow("role")),
                        contact = contactVal,
                        isActive = isActiveVal
                    )
                }
            }
        }
        return null
    }

    fun getUserById(userId: Long): User? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE user_id = ?", arrayOf(userId.toString()))
        cursor.use { c ->
            if (c.moveToFirst()) {
                val contactCol = c.getColumnIndex("contact")
                val contactVal = if (contactCol != -1 && !c.isNull(contactCol)) c.getString(contactCol) else ""
                val isActiveCol = c.getColumnIndex("is_active")
                val isActiveVal = if (isActiveCol != -1) c.getInt(isActiveCol) == 1 else true

                return User(
                    userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
                    name = c.getString(c.getColumnIndexOrThrow("name")),
                    email = c.getString(c.getColumnIndexOrThrow("email")),
                    passwordHash = c.getString(c.getColumnIndexOrThrow("password_hash")),
                    role = c.getString(c.getColumnIndexOrThrow("role")),
                    contact = contactVal,
                    isActive = isActiveVal
                )
            }
        }
        return null
    }

    fun addUser(name: String, email: String, rawPassword: String, role: String, contact: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("email", email.lowercase().trim())
            put("password_hash", PasswordUtils.hashPassword(rawPassword))
            put("role", role)
            put("contact", contact.trim())
            put("is_active", 1)
        }
        return db.insert(TABLE_USERS, null, cv)
    }

    fun getUsersByRole(role: String): List<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE role = ? ORDER BY name ASC", arrayOf(role))
        cursor.use { c ->
            val contactCol = c.getColumnIndex("contact")
            val isActiveCol = c.getColumnIndex("is_active")
            while (c.moveToNext()) {
                val contactVal = if (contactCol != -1 && !c.isNull(contactCol)) c.getString(contactCol) else ""
                val isActiveVal = if (isActiveCol != -1) c.getInt(isActiveCol) == 1 else true

                list.add(
                    User(
                        userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        email = c.getString(c.getColumnIndexOrThrow("email")),
                        passwordHash = c.getString(c.getColumnIndexOrThrow("password_hash")),
                        role = c.getString(c.getColumnIndexOrThrow("role")),
                        contact = contactVal,
                        isActive = isActiveVal
                    )
                )
            }
        }
        return list
    }

    fun updateUserStatus(userId: Long, isActive: Boolean): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("is_active", if (isActive) 1 else 0)
        }
        return db.update(TABLE_USERS, cv, "user_id = ?", arrayOf(userId.toString())) > 0
    }

    fun deleteUser(userId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_VISITOR_REQUESTS, "guard_id = ? OR homeowner_id = ?", arrayOf(userId.toString(), userId.toString()))
            db.delete(TABLE_SECURITY_ASSIGNMENTS, "guard_id = ?", arrayOf(userId.toString()))
            db.delete(TABLE_FLATS, "homeowner_id = ?", arrayOf(userId.toString()))
            val rows = db.delete(TABLE_USERS, "user_id = ?", arrayOf(userId.toString()))
            db.setTransactionSuccessful()
            return rows > 0
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            db.endTransaction()
        }
    }

    // --- BLOCK METHODS ---

    fun addBlock(blockName: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("block_name", blockName.trim())
        }
        return db.insert(TABLE_BLOCKS, null, cv)
    }

    fun getAllBlocks(): List<Block> {
        val list = mutableListOf<Block>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_BLOCKS ORDER BY block_name ASC", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    Block(
                        blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                        blockName = c.getString(c.getColumnIndexOrThrow("block_name"))
                    )
                )
            }
        }
        return list
    }

    // --- FLAT METHODS ---

    fun addFlat(flatNumber: String, blockId: Long, homeownerId: Long): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("flat_number", flatNumber.trim())
            put("block_id", blockId)
            put("homeowner_id", homeownerId)
        }
        return db.insert(TABLE_FLATS, null, cv)
    }

    fun getFlatsForBlock(blockId: Long): List<Flat> {
        val list = mutableListOf<Flat>()
        val db = readableDatabase
        val query = """
            SELECT f.*, b.block_name, u.name as homeowner_name 
            FROM $TABLE_FLATS f 
            JOIN $TABLE_BLOCKS b ON f.block_id = b.block_id 
            JOIN $TABLE_USERS u ON f.homeowner_id = u.user_id 
            WHERE f.block_id = ?
            ORDER BY f.flat_number ASC
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(blockId.toString()))
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    Flat(
                        flatId = c.getLong(c.getColumnIndexOrThrow("flat_id")),
                        flatNumber = c.getString(c.getColumnIndexOrThrow("flat_number")),
                        blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                        homeownerId = c.getLong(c.getColumnIndexOrThrow("homeowner_id")),
                        blockName = c.getString(c.getColumnIndexOrThrow("block_name")),
                        homeownerName = c.getString(c.getColumnIndexOrThrow("homeowner_name"))
                    )
                )
            }
        }
        return list
    }

    fun getAllFlatsWithDetails(): List<Flat> {
        val list = mutableListOf<Flat>()
        val db = readableDatabase
        val query = """
            SELECT f.*, b.block_name, u.name as homeowner_name, u.email as homeowner_email, u.contact as homeowner_contact 
            FROM $TABLE_FLATS f 
            JOIN $TABLE_BLOCKS b ON f.block_id = b.block_id 
            JOIN $TABLE_USERS u ON f.homeowner_id = u.user_id 
            ORDER BY b.block_name ASC, f.flat_number ASC
        """.trimIndent()
        val cursor = db.rawQuery(query, null)
        cursor.use { c ->
            val emailCol = c.getColumnIndex("homeowner_email")
            val contactCol = c.getColumnIndex("homeowner_contact")
            while (c.moveToNext()) {
                val emailVal = if (emailCol != -1 && !c.isNull(emailCol)) c.getString(emailCol) else null
                val contactVal = if (contactCol != -1 && !c.isNull(contactCol)) c.getString(contactCol) else null
                list.add(
                    Flat(
                        flatId = c.getLong(c.getColumnIndexOrThrow("flat_id")),
                        flatNumber = c.getString(c.getColumnIndexOrThrow("flat_number")),
                        blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                        homeownerId = c.getLong(c.getColumnIndexOrThrow("homeowner_id")),
                        blockName = c.getString(c.getColumnIndexOrThrow("block_name")),
                        homeownerName = c.getString(c.getColumnIndexOrThrow("homeowner_name")),
                        homeownerEmail = emailVal,
                        homeownerContact = contactVal
                    )
                )
            }
        }
        return list
    }

    fun getFlatByBlockAndNumber(blockId: Long, flatNumber: String): Flat? {
        val db = readableDatabase
        val query = """
            SELECT f.*, b.block_name, u.name as homeowner_name 
            FROM $TABLE_FLATS f 
            JOIN $TABLE_BLOCKS b ON f.block_id = b.block_id 
            JOIN $TABLE_USERS u ON f.homeowner_id = u.user_id 
            WHERE f.block_id = ? AND LOWER(f.flat_number) = LOWER(?)
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(blockId.toString(), flatNumber.trim()))
        cursor.use { c ->
            if (c.moveToFirst()) {
                return Flat(
                    flatId = c.getLong(c.getColumnIndexOrThrow("flat_id")),
                    flatNumber = c.getString(c.getColumnIndexOrThrow("flat_number")),
                    blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                    homeownerId = c.getLong(c.getColumnIndexOrThrow("homeowner_id")),
                    blockName = c.getString(c.getColumnIndexOrThrow("block_name")),
                    homeownerName = c.getString(c.getColumnIndexOrThrow("homeowner_name"))
                )
            }
        }
        return null
    }

    fun getFlatByHomeownerId(homeownerId: Long): Flat? {
        val db = readableDatabase
        val query = """
            SELECT f.*, b.block_name, u.name as homeowner_name 
            FROM $TABLE_FLATS f 
            JOIN $TABLE_BLOCKS b ON f.block_id = b.block_id 
            JOIN $TABLE_USERS u ON f.homeowner_id = u.user_id 
            WHERE f.homeowner_id = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(homeownerId.toString()))
        cursor.use { c ->
            if (c.moveToFirst()) {
                return Flat(
                    flatId = c.getLong(c.getColumnIndexOrThrow("flat_id")),
                    flatNumber = c.getString(c.getColumnIndexOrThrow("flat_number")),
                    blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                    homeownerId = c.getLong(c.getColumnIndexOrThrow("homeowner_id")),
                    blockName = c.getString(c.getColumnIndexOrThrow("block_name")),
                    homeownerName = c.getString(c.getColumnIndexOrThrow("homeowner_name"))
                )
            }
        }
        return null
    }

    // --- SECURITY ASSIGNMENTS METHODS ---

    fun addAssignment(guardId: Long, blockId: Long, dateStr: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("guard_id", guardId)
            put("block_id", blockId)
            put("assigned_date", dateStr.trim())
        }
        return db.insert(TABLE_SECURITY_ASSIGNMENTS, null, cv)
    }

    fun getGuardAssignedBlocksForDate(guardId: Long, dateStr: String): List<Block> {
        val list = mutableListOf<Block>()
        val db = readableDatabase
        val query = """
            SELECT b.* 
            FROM $TABLE_SECURITY_ASSIGNMENTS sa 
            JOIN $TABLE_BLOCKS b ON sa.block_id = b.block_id 
            WHERE sa.guard_id = ? AND sa.assigned_date = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(guardId.toString(), dateStr.trim()))
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    Block(
                        blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                        blockName = c.getString(c.getColumnIndexOrThrow("block_name"))
                    )
                )
            }
        }
        return list
    }

    fun isGuardAssignedToBlockOnDate(guardId: Long, blockId: Long, dateStr: String): Boolean {
        val db = readableDatabase
        val query = """
            SELECT 1 FROM $TABLE_SECURITY_ASSIGNMENTS 
            WHERE guard_id = ? AND block_id = ? AND assigned_date = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(guardId.toString(), blockId.toString(), dateStr.trim()))
        cursor.use { c ->
            return c.moveToFirst()
        }
    }

    fun isGuardAssignedOnDate(guardId: Long, dateStr: String): Boolean {
        val db = readableDatabase
        val query = """
            SELECT 1 FROM $TABLE_SECURITY_ASSIGNMENTS 
            WHERE guard_id = ? AND assigned_date = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(guardId.toString(), dateStr.trim()))
        cursor.use { c ->
            return c.moveToFirst()
        }
    }

    fun getAllAssignments(): List<SecurityAssignment> {
        val list = mutableListOf<SecurityAssignment>()
        val db = readableDatabase
        val query = """
            SELECT sa.*, u.name as guard_name, b.block_name 
            FROM $TABLE_SECURITY_ASSIGNMENTS sa 
            JOIN $TABLE_USERS u ON sa.guard_id = u.user_id 
            JOIN $TABLE_BLOCKS b ON sa.block_id = b.block_id 
            ORDER BY sa.assigned_date DESC, guard_name ASC
        """.trimIndent()
        val cursor = db.rawQuery(query, null)
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    SecurityAssignment(
                        assignmentId = c.getLong(c.getColumnIndexOrThrow("assignment_id")),
                        guardId = c.getLong(c.getColumnIndexOrThrow("guard_id")),
                        blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
                        assignedDate = c.getString(c.getColumnIndexOrThrow("assigned_date")),
                        guardName = c.getString(c.getColumnIndexOrThrow("guard_name")),
                        blockName = c.getString(c.getColumnIndexOrThrow("block_name"))
                    )
                )
            }
        }
        return list
    }

    fun deleteAssignment(assignmentId: Long): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_SECURITY_ASSIGNMENTS, "assignment_id = ?", arrayOf(assignmentId.toString())) > 0
    }

    // --- VISITOR REQUEST METHODS ---

    fun addVisitorRequest(
        visitorName: String,
        visitorContact: String,
        purpose: String,
        remarks: String?,
        flatId: Long,
        blockId: Long,
        guardId: Long,
        homeownerId: Long
    ): Long {
        val db = writableDatabase
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val nowStr = timeFormat.format(Date())

        val cv = ContentValues().apply {
            put("visitor_name", visitorName.trim())
            put("visitor_contact", visitorContact.trim())
            put("purpose", purpose.trim())
            put("remarks", remarks?.trim())
            put("flat_id", flatId)
            put("block_id", blockId)
            put("guard_id", guardId)
            put("homeowner_id", homeownerId)
            put("status", "PENDING")
            put("request_timestamp", nowStr)
        }
        return db.insert(TABLE_VISITOR_REQUESTS, null, cv)
    }

    fun getRequestsByGuard(guardId: Long, statusFilter: String? = null): List<VisitorRequest> {
        val list = mutableListOf<VisitorRequest>()
        val db = readableDatabase
        val queryBuilder = StringBuilder("""
            SELECT vr.*, f.flat_number, b.block_name, g.name as guard_name, h.name as homeowner_name 
            FROM $TABLE_VISITOR_REQUESTS vr 
            JOIN $TABLE_FLATS f ON vr.flat_id = f.flat_id 
            JOIN $TABLE_BLOCKS b ON vr.block_id = b.block_id 
            JOIN $TABLE_USERS g ON vr.guard_id = g.user_id 
            JOIN $TABLE_USERS h ON vr.homeowner_id = h.user_id 
            WHERE vr.guard_id = ?
        """.trimIndent())

        val args = mutableListOf<String>()
        args.add(guardId.toString())

        if (!statusFilter.isNullOrEmpty() && statusFilter != "ALL") {
            queryBuilder.append(" AND vr.status = ?")
            args.add(statusFilter)
        }

        queryBuilder.append(" ORDER BY vr.request_timestamp DESC")

        val cursor = db.rawQuery(queryBuilder.toString(), args.toTypedArray())
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(extractVisitorRequest(c))
            }
        }
        return list
    }

    fun getRequestsByHomeowner(homeownerId: Long, statusFilter: String? = null): List<VisitorRequest> {
        val list = mutableListOf<VisitorRequest>()
        val db = readableDatabase
        val queryBuilder = StringBuilder("""
            SELECT vr.*, f.flat_number, b.block_name, g.name as guard_name, h.name as homeowner_name 
            FROM $TABLE_VISITOR_REQUESTS vr 
            JOIN $TABLE_FLATS f ON vr.flat_id = f.flat_id 
            JOIN $TABLE_BLOCKS b ON vr.block_id = b.block_id 
            JOIN $TABLE_USERS g ON vr.guard_id = g.user_id 
            JOIN $TABLE_USERS h ON vr.homeowner_id = h.user_id 
            WHERE vr.homeowner_id = ?
        """.trimIndent())

        val args = mutableListOf<String>()
        args.add(homeownerId.toString())

        if (!statusFilter.isNullOrEmpty() && statusFilter != "ALL") {
            queryBuilder.append(" AND vr.status = ?")
            args.add(statusFilter)
        }

        queryBuilder.append(" ORDER BY vr.request_timestamp DESC")

        val cursor = db.rawQuery(queryBuilder.toString(), args.toTypedArray())
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(extractVisitorRequest(c))
            }
        }
        return list
    }

    fun getVisitorRequestById(requestId: Long): VisitorRequest? {
        val db = readableDatabase
        val query = """
            SELECT vr.*, f.flat_number, b.block_name, g.name as guard_name, h.name as homeowner_name 
            FROM $TABLE_VISITOR_REQUESTS vr 
            JOIN $TABLE_FLATS f ON vr.flat_id = f.flat_id 
            JOIN $TABLE_BLOCKS b ON vr.block_id = b.block_id 
            JOIN $TABLE_USERS g ON vr.guard_id = g.user_id 
            JOIN $TABLE_USERS h ON vr.homeowner_id = h.user_id 
            WHERE vr.request_id = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(requestId.toString()))
        cursor.use { c ->
            if (c.moveToFirst()) {
                return extractVisitorRequest(c)
            }
        }
        return null
    }

    fun updateVisitorRequestStatus(requestId: Long, homeownerId: Long, newStatus: String): Boolean {
        val db = writableDatabase
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val nowStr = timeFormat.format(Date())

        val cv = ContentValues().apply {
            put("status", newStatus)
            put("response_timestamp", nowStr)
        }

        // Must verify homeowner owns request and status is currently PENDING
        return db.update(
            TABLE_VISITOR_REQUESTS,
            cv,
            "request_id = ? AND homeowner_id = ? AND status = 'PENDING'",
            arrayOf(requestId.toString(), homeownerId.toString())
        ) > 0
    }

    private fun extractVisitorRequest(c: android.database.Cursor): VisitorRequest {
        val remarksIndex = c.getColumnIndex("remarks")
        val responseTimeIndex = c.getColumnIndex("response_timestamp")
        val flatNumIndex = c.getColumnIndex("flat_number")
        val blockNameIndex = c.getColumnIndex("block_name")
        val guardNameIndex = c.getColumnIndex("guard_name")
        val homeownerNameIndex = c.getColumnIndex("homeowner_name")

        return VisitorRequest(
            requestId = c.getLong(c.getColumnIndexOrThrow("request_id")),
            visitorName = c.getString(c.getColumnIndexOrThrow("visitor_name")),
            visitorContact = c.getString(c.getColumnIndexOrThrow("visitor_contact")),
            purpose = c.getString(c.getColumnIndexOrThrow("purpose")),
            remarks = if (remarksIndex != -1 && !c.isNull(remarksIndex)) c.getString(remarksIndex) else null,
            flatId = c.getLong(c.getColumnIndexOrThrow("flat_id")),
            blockId = c.getLong(c.getColumnIndexOrThrow("block_id")),
            guardId = c.getLong(c.getColumnIndexOrThrow("guard_id")),
            homeownerId = c.getLong(c.getColumnIndexOrThrow("homeowner_id")),
            status = c.getString(c.getColumnIndexOrThrow("status")),
            requestTimestamp = c.getString(c.getColumnIndexOrThrow("request_timestamp")),
            responseTimestamp = if (responseTimeIndex != -1 && !c.isNull(responseTimeIndex)) c.getString(responseTimeIndex) else null,
            flatNumber = if (flatNumIndex != -1 && !c.isNull(flatNumIndex)) c.getString(flatNumIndex) else null,
            blockName = if (blockNameIndex != -1 && !c.isNull(blockNameIndex)) c.getString(blockNameIndex) else null,
            guardName = if (guardNameIndex != -1 && !c.isNull(guardNameIndex)) c.getString(guardNameIndex) else null,
            homeownerName = if (homeownerNameIndex != -1 && !c.isNull(homeownerNameIndex)) c.getString(homeownerNameIndex) else null
        )
    }
}