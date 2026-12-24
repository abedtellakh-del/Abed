package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [SupportedAppEntity::class, OrderDecisionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun supportedAppDao(): SupportedAppDao
    abstract fun orderDecisionDao(): OrderDecisionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val DEFAULT_APPS = listOf(
            SupportedAppEntity(
                id = "jeeny",
                displayName = "جيني (Jeeny)",
                packageName = "me.jeeny.driver",
                brandColorHex = 0xFF7C3AED,
                isEnabled = true,
                acceptKeywords = "قبول,قبول الطلب,قبول الرحلة,موافقة,أوافق,Accept,Accept Ride,Confirm",
                declineKeywords = "رفض,تخطي,تجاهل,إلغاء,Decline,Reject,Skip",
                customMinPriceJod = null,
                customMaxMinutes = null,
                isBuiltIn = true,
                altPackageHints = "com.easytaxi.driver,com.jeeny.driver,me.jeeny"
            ),
            SupportedAppEntity(
                id = "petra_ride",
                displayName = "بترا رايد (Petra Ride)",
                packageName = "com.petraride.driver",
                brandColorHex = 0xFFD97706,
                isEnabled = true,
                acceptKeywords = "قبول,موافق,قبول الرحلة,قبول الطلب,تأكيد,Accept,Confirm",
                declineKeywords = "رفض,تخطي,إلغاء,غير مناسب,تجاهل,Decline,Reject,Skip,Pass",
                customMinPriceJod = null,
                customMaxMinutes = null,
                isBuiltIn = true,
                altPackageHints = "com.petra.driver,jo.petraride.driver,com.petraride"
            )
        )

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { db ->
                    INSTANCE = db
                }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "captain_filter.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.supportedAppDao()?.upsertAll(DEFAULT_APPS)
                        }
                    }
                })
                .build()
        }
    }
}
