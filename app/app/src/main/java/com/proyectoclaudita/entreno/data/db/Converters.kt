package com.proyectoclaudita.entreno.data.db

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun sessionStatusToString(s: SessionStatus): String = s.name
    @TypeConverter fun stringToSessionStatus(s: String): SessionStatus = SessionStatus.valueOf(s)
    @TypeConverter fun setStatusToString(s: SetStatus): String = s.name
    @TypeConverter fun stringToSetStatus(s: String): SetStatus = SetStatus.valueOf(s)
}
