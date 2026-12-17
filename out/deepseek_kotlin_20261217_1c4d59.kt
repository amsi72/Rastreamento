// data/local/EncomendaEntity.kt
@Entity(tableName = "encomendas")
data class EncomendaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigo: String,
    val apelido: String,
    val transportadora: String,
    val entregue: Boolean = false,
    val ultimaAtualizacao: Long = System.currentTimeMillis()
)

@Dao
interface EncomendaDao {
    @Query("SELECT * FROM encomendas ORDER BY ultimaAtualizacao DESC")
    fun listar(): Flow<List<EncomendaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(encomenda: EncomendaEntity): Long

    @Delete
    suspend fun deletar(encomenda: EncomendaEntity)
}

@Database(entities = [EncomendaEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun encomendaDao(): EncomendaDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rastreamento.db"
                ).build().also { INSTANCE = it }
            }
    }
}