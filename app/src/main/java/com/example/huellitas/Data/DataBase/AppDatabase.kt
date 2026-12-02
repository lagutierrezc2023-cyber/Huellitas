package com.example.huellitas.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.huellitas.data.dao.AppointmentDao
import com.example.huellitas.data.dao.MedicalRecordDao
import com.example.huellitas.data.dao.NotificationDao
import com.example.huellitas.data.dao.PetDao
import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.dao.VaccinationDao
import com.example.huellitas.data.entity.AppointmentEntity
import com.example.huellitas.data.entity.MedicalRecordEntity
import com.example.huellitas.data.entity.NotificationEntity
import com.example.huellitas.data.entity.PetEntity
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.entity.VaccinationEntity

// si cambian alguna tabla hay que subir la version
@Database(
    entities = [
        UserEntity::class,
        PetEntity::class,
        AppointmentEntity::class,
        MedicalRecordEntity::class,
        VaccinationEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun petDao(): PetDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun medicalRecordDao(): MedicalRecordDao
    abstract fun vaccinationDao(): VaccinationDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                val db = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "huellitas.db")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                instancia = db
                db
            }
        }
    }
}