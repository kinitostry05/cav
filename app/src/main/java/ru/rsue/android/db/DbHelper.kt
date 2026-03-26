package ru.rsue.android.db
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import ru.rsue.android.db.PostContract.Columns
class DbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "myfirstapp.db"
        private const val DATABASE_VERSION = 1
        private val SQL_CREATE_POSTS = """
            CREATE TABLE ${PostContract.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${Columns.AUTHOR} TEXT NOT NULL,
                ${Columns.AUTHOR_ID} INTEGER NOT NULL,
                ${Columns.CONTENT} TEXT NOT NULL,
                ${Columns.PUBLISHED} TEXT NOT NULL,
                ${Columns.LIKED_BY_ME} INTEGER NOT NULL DEFAULT 0,
                ${Columns.LIKES} INTEGER NOT NULL DEFAULT 0,
                ${Columns.SHARES} INTEGER NOT NULL DEFAULT 0,
                ${Columns.VIEWS} INTEGER NOT NULL DEFAULT 0,
                ${Columns.VIDEO} TEXT
            )
        """.trimIndent()
    }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_POSTS)
        insertInitialData(db)
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${PostContract.TABLE_NAME}")
        onCreate(db)
    }
    private fun insertInitialData(db: SQLiteDatabase) {
        val contentValues = ContentValues().apply {
            put(Columns.AUTHOR, "Нетология. Университет интернет-профессий")
            put(Columns.AUTHOR_ID, 2)
            put(Columns.CONTENT, "Привет, это новая Нетология! Когда-то Нетология начиналась с интенсивов по онлайн-маркетингу. Затем появились курсы по дизайну, разработке, аналитике и управлению.")
            put(Columns.PUBLISHED, "21 мая в 18:36")
            put(Columns.LIKED_BY_ME, 0)
            put(Columns.LIKES, 999)
            put(Columns.SHARES, 25)
            put(Columns.VIEWS, 5700)
            putNull(Columns.VIDEO)
        }
        db.insert(PostContract.TABLE_NAME, null, contentValues)
        ContentValues().apply {
            put(Columns.AUTHOR, "Android Dev")
            put(Columns.AUTHOR_ID, 3)
            put(Columns.CONTENT, "Вышел новый релиз Android Studio! Теперь с поддержкой Gemini AI и улучшенным композером.")
            put(Columns.PUBLISHED, "22 мая в 10:15")
            put(Columns.LIKED_BY_ME, 0)
            put(Columns.LIKES, 342)
            put(Columns.SHARES, 89)
            put(Columns.VIEWS, 2300)
            put(Columns.VIDEO, "https://rutube.ru/video/d6d08706a0747a26b2ffda977c70165a/")
            db.insert(PostContract.TABLE_NAME, null, this)
        }
    }
}
