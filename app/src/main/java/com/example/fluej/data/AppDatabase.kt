package com.example.fluej.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fluej.data.api.ApiCache
import com.example.fluej.data.api.ApiCacheDao

@Database(
    entities = [
        Member::class,
        Activity::class,
        Project::class,
        ProjectMember::class,
        ApiCache::class,
        DesempenhoMensal::class,
    ],
    version = 10,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao

    abstract fun activityDao(): ActivityDao

    abstract fun projectDao(): ProjectDao

    abstract fun apiCacheDao(): ApiCacheDao

    abstract fun desempenhoDao(): DesempenhoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_6_7 =
            object : Migration(6, 7) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `api_cache` (
                            `chave` TEXT NOT NULL,
                            `json` TEXT NOT NULL,
                            `atualizadoEm` INTEGER NOT NULL,
                            PRIMARY KEY(`chave`)
                        )
                        """.trimIndent(),
                    )
                }
            }
        private val MIGRATION_7_8 =
            object : Migration(7, 8) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `desempenho_mensal` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `mes` TEXT NOT NULL,
                            `ordem` INTEGER NOT NULL,
                            `pontos` INTEGER NOT NULL,
                            `horas` REAL NOT NULL,
                            `membrosAtivos` INTEGER NOT NULL,
                            `projetosAtivos` INTEGER NOT NULL
                        )
                        """.trimIndent(),
                    )
                }
            }

        private val MIGRATION_8_9 =
            object : Migration(8, 9) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        """
                        ALTER TABLE atividades
                        ADD COLUMN projectId TEXT
                        """.trimIndent(),
                    )
                }
            }

        private val MIGRATION_9_10 =
            object : Migration(9, 10) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `atividades_nova` (
                            `id` TEXT NOT NULL,
                            `memberId` TEXT NOT NULL,
                            `data` TEXT NOT NULL,
                            `pontos` REAL NOT NULL,
                            `descricao` TEXT NOT NULL,
                            `projectId` TEXT,
                            `tipoPontuacao` TEXT NOT NULL DEFAULT 'ATIVO',
                            `isSynced` INTEGER NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent(),
                    )

                    database.execSQL(
                        """
                        INSERT INTO `atividades_nova`
                            (`id`, `memberId`, `data`, `pontos`, `descricao`,
                             `projectId`, `tipoPontuacao`, `isSynced`)
                        SELECT
                            `id`,
                            `memberId`,
                            `data`,
                            CAST(`pontos` / 60 AS INTEGER) + ((`pontos` % 60) / 100.0),
                            `descricao`,
                            `projectId`,
                            'ATIVO',
                            `isSynced`
                        FROM `atividades`
                        """.trimIndent(),
                    )

                    database.execSQL("DROP TABLE `atividades`")
                    database.execSQL("ALTER TABLE `atividades_nova` RENAME TO `atividades`")

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `desempenho_mensal_nova` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `mes` TEXT NOT NULL,
                            `ordem` INTEGER NOT NULL,
                            `pontos` REAL NOT NULL,
                            `horas` REAL NOT NULL,
                            `membrosAtivos` INTEGER NOT NULL,
                            `projetosAtivos` INTEGER NOT NULL
                        )
                        """.trimIndent(),
                    )

                    database.execSQL(
                        """
                        INSERT INTO `desempenho_mensal_nova`
                            (`id`, `mes`, `ordem`, `pontos`, `horas`,
                             `membrosAtivos`, `projetosAtivos`)
                        SELECT
                            `id`, `mes`, `ordem`,
                            CAST(`pontos` / 60 AS INTEGER) + ((`pontos` % 60) / 100.0),
                            `horas`, `membrosAtivos`, `projetosAtivos`
                        FROM `desempenho_mensal`
                        """.trimIndent(),
                    )

                    database.execSQL("DROP TABLE `desempenho_mensal`")
                    database.execSQL(
                        "ALTER TABLE `desempenho_mensal_nova` RENAME TO `desempenho_mensal`",
                    )
                }
            }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance =
                    Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "fluej_database",
                    )
                        .addMigrations(
                            MIGRATION_6_7,
                            MIGRATION_7_8,
                            MIGRATION_8_9,
                            MIGRATION_9_10,
                        )
                        .fallbackToDestructiveMigration()
                        .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
