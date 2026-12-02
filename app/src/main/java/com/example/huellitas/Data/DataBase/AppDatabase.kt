package com.example.huellitas.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.huellitas.data.dao.AppointmentDao
import com.example.huellitas.data.dao.MedicalRecordDao
import com.example.huellitas.data.dao.PetDao
import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.dao.VaccinationDao
import com.example.huellitas.data.entity.Appointment
import com.example.huellitas.data.entity.MedicalRecord
import com.example.huellitas.data.entity.Notification
import com.example.huellitas.data.entity.Pet
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.entity.Vaccination
import com.example.huellitas.data.dao.NotificationDao

@Database(
    entities = [
        UserEntity::class,
        Pet::class,
        Appointment::class,
        MedicalRecord::class,
        Vaccination::class,
        Notification::class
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