package com.muslim.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DashboardEntity::class,
        DashboardWidgetEntity::class,
        TaskEntity::class,
        SubtaskEntity::class,
        ProjectEntity::class,
        MilestoneEntity::class,
        NoteEntity::class,
        PlannerEventEntity::class,
        HabitEntity::class,
        HabitCheckInEntity::class,
        IslamicDailyLogEntity::class,
        FocusSessionEntity::class,
        QuranBookmarkEntity::class,
        DhikrCountEntity::class,
        NotificationEntity::class,
        CommunicationEntity::class,
        AutomationRuleEntity::class,
        AutomationLogEntity::class,
        OperatorLogEntity::class,
        AssistantMessageEntity::class,
        FocusProfileEntity::class,
        CityItemEntity::class,
        FocusAchievementEntity::class,
        RewardEventEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MuslimDatabase : RoomDatabase() {
    abstract fun dashboardDao(): DashboardDao
    abstract fun plannerDao(): PlannerDao
    abstract fun lifeDao(): LifeDao
    abstract fun inboxDao(): InboxDao
    abstract fun automationDao(): AutomationDao
    abstract fun focusDao(): FocusDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS tasks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, dueAt INTEGER, priority INTEGER NOT NULL, isCompleted INTEGER NOT NULL, projectId INTEGER, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS projects (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS planner_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, startsAt INTEGER NOT NULL, endsAt INTEGER, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, weeklyTarget INTEGER NOT NULL, createdAt INTEGER NOT NULL, isArchived INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habit_checkins (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, habitId INTEGER NOT NULL, dateKey TEXT NOT NULL, completedAt INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habit_checkins_habitId_dateKey ON habit_checkins (habitId,dateKey)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS islamic_daily_logs (dateKey TEXT NOT NULL PRIMARY KEY, fajr INTEGER NOT NULL, dhuhr INTEGER NOT NULL, asr INTEGER NOT NULL, maghrib INTEGER NOT NULL, isha INTEGER NOT NULL, quranPages INTEGER NOT NULL, morningAdhkar INTEGER NOT NULL, eveningAdhkar INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS focus_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, durationMinutes INTEGER NOT NULL, completedAt INTEGER NOT NULL)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN category TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE tasks ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE tasks ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tasks ADD COLUMN recurrence TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE projects ADD COLUMN dueAt INTEGER")
                db.execSQL("ALTER TABLE projects ADD COLUMN status TEXT NOT NULL DEFAULT 'ACTIVE'")
                db.execSQL("ALTER TABLE notes ADD COLUMN category TEXT NOT NULL DEFAULT 'GENERAL'")
                db.execSQL("ALTER TABLE notes ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN linkedProjectId INTEGER")
                db.execSQL("ALTER TABLE notes ADD COLUMN linkedTaskId INTEGER")
                db.execSQL("ALTER TABLE planner_events ADD COLUMN recurrence TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE planner_events ADD COLUMN reminderMinutes INTEGER")
                db.execSQL("ALTER TABLE habits ADD COLUMN reminderMinute INTEGER")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN taskId INTEGER")

                db.execSQL("CREATE TABLE IF NOT EXISTS subtasks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, taskId INTEGER NOT NULL, title TEXT NOT NULL, isDone INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS project_milestones (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, title TEXT NOT NULL, dueAt INTEGER, isDone INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS quran_bookmarks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, surahName TEXT NOT NULL, ayahNumber INTEGER NOT NULL, note TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS dhikr_counts (dateKey TEXT NOT NULL, dhikrId TEXT NOT NULL, count INTEGER NOT NULL, updatedAt INTEGER NOT NULL, PRIMARY KEY(dateKey, dhikrId))")
                db.execSQL("CREATE TABLE IF NOT EXISTS notifications (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, type TEXT NOT NULL, title TEXT NOT NULL, body TEXT NOT NULL, delivered INTEGER NOT NULL, isRead INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS communications (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sender TEXT NOT NULL, source TEXT NOT NULL, body TEXT NOT NULL, summary TEXT NOT NULL, priority TEXT NOT NULL, draftReply TEXT NOT NULL, receivedAt INTEGER NOT NULL, isRead INTEGER NOT NULL, linkedTaskId INTEGER)")
                db.execSQL("CREATE TABLE IF NOT EXISTS automation_rules (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, triggerType TEXT NOT NULL, triggerValue TEXT NOT NULL, actionType TEXT NOT NULL, actionValue TEXT NOT NULL, enabled INTEGER NOT NULL, createdAt INTEGER NOT NULL, lastRunAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS automation_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, ruleId INTEGER NOT NULL, ruleName TEXT NOT NULL, triggerType TEXT NOT NULL, actionType TEXT NOT NULL, message TEXT NOT NULL, success INTEGER NOT NULL, executedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS operator_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, actionType TEXT NOT NULL, target TEXT NOT NULL, description TEXT NOT NULL, success INTEGER NOT NULL, executedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS assistant_messages (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, role TEXT NOT NULL, content TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Extend focus_sessions (existing rows become completed sessions with legacy data).
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN plannedMinutes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN focusedSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN status TEXT NOT NULL DEFAULT 'COMPLETED'")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN coinsAwarded INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN pointsAwarded INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN streakBonus INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN deepFocus INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN sessionKey TEXT")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN dayKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN startedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN endedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN isEarly INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE focus_sessions ADD COLUMN blockedCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "UPDATE focus_sessions SET plannedMinutes = durationMinutes, focusedSeconds = durationMinutes * 60, " +
                        "sessionKey = 'legacy-' || id, endedAt = completedAt, " +
                        "startedAt = completedAt - durationMinutes * 60000, " +
                        "dayKey = strftime('%Y-%m-%d', completedAt / 1000, 'unixepoch', 'localtime') " +
                        "WHERE plannedMinutes = 0"
                )

                // Focus profile (wallet, points, streak).
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS focus_profile (id INTEGER NOT NULL, coins INTEGER NOT NULL, " +
                        "points INTEGER NOT NULL, totalCoinsEarned INTEGER NOT NULL, totalCoinsSpent INTEGER NOT NULL, " +
                        "currentStreak INTEGER NOT NULL, longestStreak INTEGER NOT NULL, lastFocusDay TEXT NOT NULL, " +
                        "createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, PRIMARY KEY(id))"
                )

                // City items: placed objects and stored inventory.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS city_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "itemId TEXT NOT NULL, gridX INTEGER NOT NULL, gridY INTEGER NOT NULL, rotation INTEGER NOT NULL, " +
                        "level INTEGER NOT NULL, isPlaced INTEGER NOT NULL, purchasedAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)"
                )

                // Unlocked achievements.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS focus_achievements (id TEXT NOT NULL, unlockedAt INTEGER NOT NULL, " +
                        "rewardedCoins INTEGER NOT NULL, rewardedPoints INTEGER NOT NULL, isSeen INTEGER NOT NULL, PRIMARY KEY(id))"
                )

                // Reward ledger with a uniqueness guarantee against double rewards.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS focus_reward_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "sessionKey TEXT NOT NULL, kind TEXT NOT NULL, coins INTEGER NOT NULL, points INTEGER NOT NULL, " +
                        "description TEXT NOT NULL, descriptionAr TEXT NOT NULL, createdAt INTEGER NOT NULL)"
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_focus_reward_events_sessionKey_kind ON focus_reward_events (sessionKey, kind)")
            }
        }

        @Volatile
        private var instance: MuslimDatabase? = null

        fun getInstance(context: Context): MuslimDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MuslimDatabase::class.java, "muslim.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build()
                .also { instance = it }
        }
    }
}
