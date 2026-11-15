# Prompt Log

## Prompt 01

- Tool Used: Gemini
- File(s) Affected: GameEntity.kt
- Prompt: "Where do i start with the db i need to map out my fields in GameEntity right? how?"
- Output:
```kotlin
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val gameID: Long = 0L,
    val rawgID: Int? = null,
    val title: String,
    val platform: String,
    val status: String,
    val rating: Float,
    val coverUrl: String? = null,
    val dataAdded: Long
)
```
- How i used it: Verified the fields against my design document, adapted fields to match my design doc and removed nullable fields as all fields should always be filled in as per my design
