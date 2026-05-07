package com.example.recipe

/**
 *  Recipe — Complete Code Documentation
 *  Beginner-Friendly Guide to Every File and What It Does
 *
 * ---
 *
 * ## 📖 How to Read This Document
 *
 * Think of this app like a restaurant kitchen:
 * - **Data Layer** = the kitchen storage (fridge, pantry, delivery trucks)
 * - **Domain Layer** = the recipes and chef's instructions
 * - **DI Layer** = the manager who assigns tools to each chef
 * - **UI Layer** = the dining room where customers see and interact with everything
 *
 * ---
 *
 * ## 🗂️ Project Structure Overview
 *
 * ```
 * com. Recipe/
 * ├── MenuApp.kt              ← App starting point
 * ├── MainActivity.kt         ← The single screen that holds everything
 * ├── data/                   ← How we get and store data
 * │   ├── local/              ← Room database (stored on device)
 * │   ├── remote/             ← Spoonacular API (from internet)
 * │   ├── datastore/          ← User preferences (settings storage)
 * │   ├── repository/         ← Coordinates local + remote data
 * │   └── worker/             ← Background sync jobs
 * ├── domain/                 ← Business logic (pure Kotlin, no Android)
 * │   ├── model/              ← Data shapes the app uses internally
 * │   ├── mapper/             ← Converts between data formats
 * │   ├── usecase/            ← One task = one use case class
 * │   └── util/               ← Helper utilities
 * ├── di/                     ← Dependency Injection (wiring everything together)
 * └── ui/                     ← Everything the user sees
 *     ├── navigation/         ← Moving between screens
 *     ├── home/               ← Home feed screen
 *     ├── search/             ← Search screen
 *     ├── detail/             ← Recipe detail screen
 *     ├── favorites/          ← Saved recipes screen
 *     ├── mealplan/           ← Meal planning screen
 *     ├── settings/           ← App settings screen
 *     ├── components/         ← Reusable UI pieces
 *     ├── common/             ← Shared state definitions
 *     └── theme/              ← Colors and styling
 * ```
 *
 * ---
 *
 * # 🚀 App Entry Points
 *
 * ---
 *
 * ## `RecipeApplication.kt`
 *
 * **What it is:** The very first class Android creates when the app launches.
 * Think of it as the app's "main office" that opens before anything else.
 *
 * ```kotlin
 * // Tells Android this is a special Application class, not a regular screen
 * class RecipeApplication : Application() {
 *
 *     'by lazy' means AppContainer is only created the FIRST time something asks for it
 *     This saves memory — we don't build the whole dependency graph at startup
 *     val container: AppContainer by lazy {
 *         AppContainer(this)  // 'this' = the app context, passed to AppContainer
 *     }
 *
 *     override fun onCreate() {
 *         super.onCreate()        // Always call the parent first
 *         initWorkManager()       // Set up background sync
 *         SyncScheduler.schedule(this)  // Start the hourly sync job
 *     }
 *
 *     // Sets up WorkManager with our custom factory so it knows how to
 *     // create SyncWorker with its dependencies (repositories)
 *     private fun initWorkManager() {
 *         val config = Configuration.Builder()
 *             .setWorkerFactory(
 *                 SyncWorkerFactory(
 *                     recipeRepository = container.recipeRepository,
 *                     preferencesRepository = container.preferencesRepository
 *                 )
 *             )
 *             .build()
 *         // We manually initialize WorkManager so we can inject dependencies
 *         into workers WorkManager.initialize(this, config)
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `MainActivity.kt`
 *
 * **What it is:** The one and only Android Activity (screen container). In Jetpack Compose apps,
 * we typically have just one Activity that hosts all our Compose screens.
 *
 * ```kotlin
 * class MainActivity : ComponentActivity() {
 *     override fun onCreate(savedInstanceState: Bundle?) {
 *         super.onCreate(savedInstanceState)
 *
 *         // Makes the app draw behind the status bar and navigation bar
 *         // for a modern edge-to-edge look
 *         enableEdgeToEdge()
 *
 *         // setContent replaces the old XML layout system
 *         // Everything inside here is drawn using Jetpack Compose
 *         setContent {
 *             RecipeAppRoot()   // Our root composable that sets up the whole app
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * # 💾 Data Layer
 *
 * ---
 *
 * ## `data/local/entity/RecipeEntity.kt`
 *
 * **What it is:** A blueprint that tells Room exactly how to create a `recipes` table
 * in the SQLite database.
 * Each field becomes a column.
 *
 * ```kotlin
 * // @Entity tells Room "this class = one table in the database"
 * // tableName = the actual SQL table name
 * @Entity(tableName = "recipes")
 * data class RecipeEntity(
 *     @PrimaryKey val id: Int,         // @PrimaryKey = unique identifier, like a recipe's ID number
 *     val title: String,               // Recipe name
 *     val image: String,               // URL to the recipe photo
 *     val imageType: String,           // File type e.g. "jpg"
 *     val readyInMinutes: Int,         // How long to cook
 *     val serving: Int,                // How many people it feeds
 *     val sourceUrl: String,           // Original website URL
 *     val summary: String,             // Short description
 *     val instructions: String,        // Step-by-step cooking guide
 *     val vegetarian: Boolean,         // true/false dietary flags
 *     val vegan: Boolean,
 *     val glutenFree: Boolean,
 *     val dairyFree: Boolean,
 *     val aggregateLikes: Int,         // How many people liked it on Spoonacular
 *     val spoonacularScore: Double,    // Quality score from Spoonacular
 *     val pricePerServing: Double,     // Estimated cost per person
 *     val cuisines: String,            // Stored as JSON string e.g. '["Italian","French"]'
 *     val dishTypes: String,           // e.g. '["main course","dinner"]'
 *     val diets: String,               // e.g. '["vegetarian","gluten free"]'
 *     val isFavorite: Boolean = false, // Has the user saved this? Defaults to false
 *     val lastUpdated: Long = System.currentTimeMillis() // Timestamp of last refresh
 * )
 * ```
 *
 * > 💡 **Why store cuisines as a JSON string?** SQLite doesn't support lists/arrays natively.
 * So we convert `List<String>` to a JSON string like `'["Italian"]'` when saving,
 * and convert it back when reading. The `DomainMappers.kt` handles this conversion.
 *
 * ---
 *
 * ## `data/local/entity/RecipeFtsEntity.kt`
 *
 * **What it is:** A special "search index" table that makes text searches superfast.
 * FTS stands for Full-Text Search.
 *
 * ```kotlin
 * // @Fts4 creates a virtual FTS4 table — a special SQLite table optimized
 * // for searching text content extremely quickly
 * @Entity(tableName = "recipes_fts")
 * @Fts4(contentEntity = RecipeEntity::class)  // Links to the main recipes table
 * data class RecipeFtsEntity(
 *     // Only the fields we want to be searchable are included here
 *     val title: String,
 *     val summary: String,
 *     val cuisines: String,
 *     val dishTypes: String,
 *     val diets: String
 * )
 * ```
 *
 * > 💡 **Why do we need a separate FTS table?**
 * Regular SQL `LIKE '%chicken%'` searches are slow because they scan every row.
 * FTS4 builds an index (like a book index) so searching "chicken" finds all matching recipes
 * almost instantly, even offline.
 *
 * ---
 *
 * ## `data/local/entity/MealPlanEntity.kt`
 *
 * **What it is:** Defines the `meal_plans` database table for storing daily meal plans.
 *
 * ```kotlin
 * @Entity(tableName = "meal_plans")
 * data class MealPlanEntity(
 *     @PrimaryKey(autoGenerate = true) val id: Int = 0, // Room auto-assigns a unique ID
 *     val date: Long,          // The day this meal is planned for (stored as epoch milliseconds)
 *     val slot: Int,           // 1 = Breakfast, 2 = Lunch, 3 = Dinner
 *     val recipeId: Int,       // Which recipe is planned
 *     val recipeTitle: String, // Recipe name (cached to avoid extra DB lookups)
 *     val recipeImage: String, // Image URL (cached for the same reason)
 *     val serving: Int,
 *     val readyInMinutes: Int,
 *     val sourceUrl: String,
 *     val lastUpdated: Long = System.currentTimeMillis()
 * )
 * ```
 *
 * > 💡 **What is epoch milliseconds?** It's the number of milliseconds since January 1, 1970.
 * It's how computers universally store dates/times as a simple number.
 * `System.currentTimeMillis()` gives you the current time in this format.
 *
 * ---
 *
 * ## `data/local/entity/FavoriteEntity.kt`
 *
 * **What it is:** A lightweight table that stores just the essentials of a favorited
 * recipe, so the Favorites screen loads fast without joining other tables.
 *
 * ```kotlin
 * @Entity(tableName = "favorites")
 * data class FavoriteEntity(
 *     @PrimaryKey val recipeId: Int,  // Same ID as in the recipes table
 *     val title: String,
 *     val image: String,
 *     val readyInMinutes: Int,
 *     val serving: Int,
 *     val savedAt: Long = System.currentTimeMillis()  // When the user favorited it
 * )
 * ```
 *
 * ---
 *
 * ## `data/local/dao/RecipeDao.kt`
 *
 * **What it is:** A DAO (Data Access Object) is like a menu of all the database
 * operations you can do on recipes.
 * You write Kotlin functions, Room generates the SQL for you.
 *
 * ```kotlin
 * @Dao  // Tells Room this interface contains database operations
 * interface RecipeDao {
 *
 *     // INSERT OR REPLACE means: if a recipe with this ID exists, update it
 *     // If it doesn't exist, create it. This is called "upsert"
 *     @Insert(onConflict = OnConflictStrategy.REPLACE)
 *     suspend fun insertRecipes(recipes: List<RecipeEntity>)
 *     // 'suspend' means this runs asynchronously (won't freeze the UI)
 *
 *     @Insert(onConflict = OnConflictStrategy.REPLACE)
 *     suspend fun insertRecipe(recipe: RecipeEntity)
 *
 *     @Update
 *     suspend fun updateRecipe(recipe: RecipeEntity)
 *
 *     // Raw SQL query — deletes one specific recipe by its ID
 *     @Query("DELETE FROM recipes WHERE id = :id")
 *     suspend fun deleteRecipeById(id: Int)
 *     // :id is a parameter — Room safely inserts the actual value here
 *
 *     // Deletes all recipes the user hasn't saved as favorites
 *     // Called before a fresh sync so we don't keep stale data forever
 *     @Query("DELETE FROM recipes WHERE isFavorite = 0")
 *     suspend fun clearNonFavorites()
 *
 *     // Returns a Flow<RecipeEntity?> — Flow means this is a "live" stream
 *     // Any time the database changes, this automatically emits the new value
 *     // The '?' means it might return null if no recipe with that ID exists
 *     @Query("SELECT * FROM recipes WHERE id = :id")
 *     fun getRecipeById(id: Int): Flow<RecipeEntity?>
 *
 *     @Query("SELECT * FROM recipes ORDER BY lastUpdated DESC")
 *     fun getAllRecipes(): Flow<List<RecipeEntity>>
 *
 *     @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY lastUpdated DESC")
 *     fun getFavoriteRecipes(): Flow<List<RecipeEntity>>
 *
 *     // FTS search query — searches the FTS virtual table and joins with recipes
 *     // The '*' at the end enables prefix matching: "chick*" matches "chicken"
 *     // Results sorted by popularity (aggregateLikes) since FTS4 has no rank column
 *     @Query("""
 *         SELECT recipes.* FROM recipes
 *         INNER JOIN recipes_fts ON recipes.rowid = recipes_fts.rowid
 *         WHERE recipes_fts MATCH :query || '*'
 *         ORDER BY recipes.aggregateLikes DESC
 *     """)
 *     fun searchRecipesLocally(query: String): Flow<List<RecipeEntity>>
 *
 *     @Query("SELECT * FROM recipes ORDER BY aggregateLikes DESC LIMIT :limit")
 *     fun getTopRatedRecipes(limit: Int = 20): Flow<List<RecipeEntity>>
 *
 *     // Simple update to flip the favorite flag on one recipe
 *     @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
 *     suspend fun setFavorite(id: Int, isFavorite: Boolean)
 * }
 * ```
 *
 * ---
 *
 * ## `data/local/dao/MealPlanDao.kt`
 *
 * **What it is:** Database operations for meal plans.
 *
 * ```kotlin
 * @Dao
 * interface MealPlanDao {
 *
 *     @Insert(onConflict = OnConflictStrategy.REPLACE)
 *     suspend fun insertMealPlan(meals: List<MealPlanEntity>)
 *
 *     @Insert(onConflict = OnConflictStrategy.REPLACE)
 *     suspend fun insertMeal(meal: MealPlanEntity)
 *
 *     @Delete
 *     suspend fun deleteMeal(meal: MealPlanEntity)
 *
 *     @Query("DELETE FROM meal_plans WHERE date = :date")
 *     suspend fun clearMealPlanForDay(date: Long)  // Clears one day's plan
 *
 *     @Query("DELETE FROM meal_plans")
 *     suspend fun clearAll()
 *
 *     // Gets meals for one specific day, ordered by slot (breakfast first, dinner last)
 *     @Query("SELECT * FROM meal_plans WHERE date = :date ORDER BY slot ASC")
 *     fun getMealPlanForDay(date: Long): Flow<List<MealPlanEntity>>
 *
 *     // Gets meals for a range of dates — used for weekly view
 *     // BETWEEN is inclusive on both ends
 *     @Query("SELECT * FROM meal_plans WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, slot ASC")
 *     fun getMealPlanForRange(startDate: Long, endDate: Long): Flow<List<MealPlanEntity>>
 * }
 * ```
 *
 * ---
 *
 * ## `data/local/dao/FavoriteDao.kt`
 *
 * **What it is:** Database operations for the favorites table.
 *
 * ```kotlin
 * @Dao
 * interface FavoriteDao {
 *
 *     @Insert(onConflict = OnConflictStrategy.REPLACE)
 *     suspend fun addFavorite(favorite: FavoriteEntity)
 *
 *     @Query("DELETE FROM favorites WHERE recipeId = :recipeId")
 *     suspend fun removeFavorite(recipeId: Int)
 *
 *     @Query("SELECT * FROM favorites ORDER BY savedAt DESC")
 *     fun getAllFavorites(): Flow<List<FavoriteEntity>>
 *
 *     // EXISTS returns true/false — efficient check without loading the full record
 *     @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE recipeId = :recipeId)")
 *     fun isFavorite(recipeId: Int): Flow<Boolean>
 *
 *     @Query("SELECT COUNT(*) FROM favorites")
 *     fun getFavoritesCount(): Flow<Int>
 * }
 * ```
 *
 * ---
 *
 * ## `data/local/AppDatabase.kt`
 *
 * **What it is:** The database itself — the single point that connects all tables
 * and DAOs.
 *
 * ```kotlin
 * // @Database registers all tables (entities) and sets the version number
 * // exportSchema = true saves the schema to a file for version tracking
 * @Database(
 *     entities = [
 *         RecipeEntity::class,    // recipes table
 *         RecipeFtsEntity::class, // recipes_fts search index
 *         MealPlanEntity::class,  // meal_plans table
 *         FavoriteEntity::class   // favorites table
 *     ],
 *     version = 1,
 *     exportSchema = true
 * )
 * abstract class AppDatabase : RoomDatabase() {
 *
 *     // These abstract functions are implemented by Room automatically
 *     // Call database.recipeDao() to get the RecipeDao instance
 *     abstract fun recipeDao(): RecipeDao
 *     abstract fun mealPlanDao(): MealPlanDao
 *     abstract fun favoriteDao(): FavoriteDao
 *
 *     companion object {
 *         private const val DATABASE_NAME = "recipe_app_db"
 *
 *         // @Volatile means changes to INSTANCE are immediately visible to all threads
 *         @Volatile
 *         private var INSTANCE: AppDatabase? = null
 *
 *         // Singleton pattern — ensures only ONE database instance exists
 *         // synchronized(this) prevents two threads from creating the database simultaneously
 *         fun getInstance(context: Context): AppDatabase {
 *             return INSTANCE ?: synchronized(this) {
 *                 Room.databaseBuilder(
 *                     context.applicationContext,
 *                     AppDatabase::class.java,
 *                     DATABASE_NAME
 *                 )
 *                     .fallbackToDestructiveMigration() // If schema changes, wipe and rebuild
 *                     .build()
 *                     .also { INSTANCE = it }  // Save the new instance
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `data/remote/dto/SpoonacularDtos.kt`
 *
 * **What it is:**
 * DTOs (Data Transfer Objects) are classes that mirror exactly what the Spoonacular API
 * sends back as JSON. They're like a translation dictionary between JSON and Kotlin.
 *
 * ```kotlin
 * // @Serializable tells the kotlinx.serialization library:
 * // "you can convert this class to/from JSON automatically"
 * @Serializable
 * data class RecipeSearchResponseDto(
 *     // @SerialName maps the JSON key name to our Kotlin property name
 *     // The JSON says "results", our Kotlin property is also "results"
 *     @SerialName("results") val results: List<RecipeSearchItemDto> = emptyList(),
 *     @SerialName("offset") val offset: Int = 0,          // How many results were skipped
 *     @SerialName("number") val number: Int = 0,          // Results returned this page
 *     @SerialName("totalResults") val totalResults: Int = 0,  // Total matches found
 *     @SerialName("totalNumber") val totalNumber: Int = 0     // Alternative field name Spoonacular uses
 *     // All fields have defaults (= 0, = emptyList()) so if Spoonacular
 *     // forgets to include a field, the app won't crash
 * )
 *
 * @Serializable
 * data class RecipeDetailDto(
 *     @SerialName("id") val id: Int,
 *     @SerialName("title") val title: String,
 *     @SerialName("image") val image: String = "",
 *     @SerialName("imageType") val imageType: String = "jpg",
 *     @SerialName("readyInMinutes") val readyInMinutes: Int = 0,
 *     @SerialName("serving") val serving: Int = 1,       // We renamed from "servings" to "serving"
 *     @SerialName("sourceUrl") val sourceUrl: String = "",
 *     @SerialName("summary") val summary: String = "",
 *     @SerialName("instructions") val instructions: String? = null,  // '?' = nullable, can be missing
 *     @SerialName("vegetarian") val vegetarian: Boolean = false,
 *     @SerialName("vegan") val vegan: Boolean = false,
 *     @SerialName("glutenFree") val glutenFree: Boolean = false,
 *     @SerialName("dairyFree") val dairyFree: Boolean = false,
 *     @SerialName("aggregateLikes") val aggregateLikes: Int = 0,
 *     @SerialName("spoonacularScore") val spoonacularScore: Double = 0.0,
 *     @SerialName("pricePerServing") val pricePerServing: Double = 0.0,
 *     @SerialName("cuisines") val cuisines: List<String> = emptyList(),
 *     @SerialName("dishTypes") val dishTypes: List<String> = emptyList(),
 *     @SerialName("diets") val diets: List<String> = emptyList(),
 *     @SerialName("extendedIngredients") val extendedIngredients: List<IngredientDto> = emptyList()
 * )
 * ```
 *
 * ---
 *
 * ## `data/remote/api/SpoonacularApiService.kt`
 *
 * **What it is:** Defines all the API calls we make to Spoonacular.
 * Retrofit reads this interface and automatically creates the actual HTTP network code.
 *
 * ```kotlin
 * interface SpoonacularApiService {
 *
 *     // @GET means HTTP GET request (fetching data, not sending)
 *     // The string is the URL path — added after the base URL
 *     @GET("recipes/complexSearch")
 *     suspend fun searchRecipes(
 *         // @Query adds ?key=value to the URL automatically
 *         @Query("query") query: String,           // The search term
 *         @Query("number") number: Int = 20,       // How many results to return
 *         @Query("offset") offset: Int = 0,        // For pagination
 *         @Query("addRecipeInformation") addRecipeInformation: Boolean = true, // Include full details
 *         @Query("fillIngredients") fillIngredients: Boolean = false,
 *         @Query("cuisine") cuisine: String? = null,    // null params are NOT added to the URL
 *         @Query("diet") diet: String? = null,
 *         @Query("type") mealType: String? = null,
 *         @Query("maxReadyTime") maxReadyTime: Int? = null,
 *         @Query("sort") sort: String = "popularity"
 *     ): RecipeSearchResponseDto  // Returns this DTO when the call succeeds
 *
 *     // {id} in the path is replaced by the actual recipeId value
 *     // e.g. "recipes/12345/information"
 *     @GET("recipes/{id}/information")
 *     suspend fun getRecipeById(
 *         @Path("id") id: Int,  // @Path replaces {id} in the URL
 *         @Query("includeNutrition") includeNutrition: Boolean = false
 *     ): RecipeDetailDto
 *
 *     @GET("recipes/random")
 *     suspend fun getRandomRecipes(
 *         @Query("number") number: Int = 20,
 *         @Query("tags") tags: String? = null
 *     ): RandomRecipesResponseDto
 *
 *     @GET("mealplanner/generate")
 *     suspend fun generateMealPlan(
 *         @Query("timeFrame") timeFrame: String = "day",
 *         @Query("targetCalories") targetCalories: Int = 2000,
 *         @Query("diet") diet: String? = null,
 *         @Query("exclude") exclude: String? = null
 *     ): MealPlanResponseDto
 * }
 * ```
 *
 * ---
 *
 * ## `data/remote/NetworkClient.kt`
 *
 * **What it is:** Builds and configures the HTTP client.
 * Like setting up the rules for how all network requests behave.
 *
 * ```kotlin
 * object NetworkClient {  // 'object' = singleton, only one instance ever exists
 *
 *     private const val BASE_URL = "https://api.spoonacular.com/"
 *     private const val TIMEOUT_SECONDS = 30L
 *
 *     // Configures the JSON parser
 *     // ignoreUnknownKeys: don't crash if Spoonacular adds new fields we don't know about
 *     // coerceInputValues: if a non-nullable field is null in JSON, use the default instead
 *     // isLenient: accept slightly malformed JSON
 *     // explicitNulls: don't require fields to be present if they have defaults
 *     private val json = Json {
 *         ignoreUnknownKeys = true
 *         coerceInputValues = true
 *         isLenient = true
 *         explicitNulls = false
 *     }
 *
 *     // This interceptor runs before EVERY request
 *     // It automatically adds ?apiKey=... to every URL so we never forget it
 *     private val apiKeyInterceptor = Interceptor { chain ->
 *         val original = chain.request()
 *         val urlWithKey = original.url.newBuilder()
 *             .addQueryParameter("apiKey", BuildConfig.SPOONACULAR_API_KEY)
 *             .build()
 *         android.util.Log.d("NetworkClient", "Request URL: $urlWithKey")  // Debug logging
 *         chain.proceed(original.newBuilder().url(urlWithKey).build())
 *     }
 *
 *     // This interceptor checks every RESPONSE for errors
 *     // If we get an HTML error page or 401/402, throw a readable exception
 *     private val htmlErrorInterceptor = Interceptor { chain ->
 *         val response = chain.proceed(chain.request())
 *         when {
 *             response.code == 401 -> {  // Unauthorized — bad API key
 *                 response.close()
 *                 throw java.io.IOException("API key invalid or unauthorized (401)")
 *             }
 *             response.code == 402 -> {  // Payment required — daily quota exceeded
 *                 response.close()
 *                 throw java.io.IOException("Daily quota exceeded (402)")
 *             }
 *             response.header("Content-Type")?.contains("text/html") == true -> {
 *                 response.close()  // Must close to release resources
 *                 throw java.io.IOException("Got HTML instead of JSON — check API key")
 *             }
 *             else -> response  // All good, pass the response through
 *         }
 *     }
 *
 *     // Logs all request/response details in debug builds only
 *     private val loggingInterceptor = HttpLoggingInterceptor().apply {
 *         level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
 *                 else HttpLoggingInterceptor.Level.NONE
 *     }
 *
 *     // 'by lazy' means the OkHttpClient is only created when first needed
 *     private val okHttpClient: OkHttpClient by lazy {
 *         OkHttpClient.Builder()
 *             .addInterceptor(apiKeyInterceptor)       // 1st: add API key
 *             .addInterceptor(htmlErrorInterceptor)    // 2nd: check for errors
 *             .addInterceptor(loggingInterceptor)      // 3rd: log everything
 *             .retryOnConnectionFailure(true)          // Auto-retry on network glitches
 *             .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
 *             .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
 *             .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
 *             .build()
 *     }
 *
 *     private val retrofit: Retrofit by lazy {
 *         val contentType = "application/json".toMediaType()
 *         Retrofit.Builder()
 *             .baseUrl(BASE_URL)
 *             .client(okHttpClient)
 *             // Tells Retrofit to use kotlinx.serialization for JSON parsing
 *             .addConverterFactory(json.asConverterFactory(contentType))
 *             .build()
 *     }
 *
 *     // Creates the actual API service implementation
 *     fun create(): SpoonacularApiService =
 *         retrofit.create(SpoonacularApiService::class.java)
 * }
 * ```
 *
 * ---
 *
 * ## `data/datastore/PreferencesKeys.kt`
 *
 * **What it is:**
 * A central place holding all the "keys" used to store and retrieve settings
 * from DataStore. Like a list of drawer labels.
 *
 * ```kotlin
 * object PreferencesKeys {
 *     // Each key has a type and a name
 *     // The name is what gets stored on disk — keep it simple and unique
 *     val DAILY_CALORIE_TARGET = intPreferencesKey("daily_calorie_target")
 *     val PREFERRED_DIET = stringPreferencesKey("preferred_diet")
 *     val PREFERRED_CUISINE = stringPreferencesKey("preferred_cuisine")
 *     val EXCLUDED_INGREDIENTS = stringPreferencesKey("excluded_ingredients")
 *     val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
 *     val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
 *     val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
 * }
 * ```
 *
 * ---
 *
 * ## `data/datastore/UserPreferencesDataStore.kt`
 *
 * **What it is:** A wrapper around Android's DataStore that provides clean Kotlin functions
 * for reading and writing user preferences.
 *
 * ```kotlin
 * // This extension property creates ONE DataStore per app (singleton)
 * // "user_preferences" is the filename on disk
 * private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")
 *
 * // A plain data class representing all preferences at one point in time
 * data class UserPreferences(
 *     val dailyCalorieTarget: Int = 2000,       // Default values used on first launch
 *     val preferredDiet: String = "",
 *     val preferredCuisine: String = "",
 *     val excludedIngredients: String = "",
 *     val darkModeEnabled: Boolean = false,
 *     val notificationsEnabled: Boolean = true,
 *     val lastSyncTimestamp: Long = 0L
 * )
 *
 * class UserPreferencesDataStore(context: Context) {
 *
 *     private val dataStore = context.dataStore
 *
 *     // This Flow emits a new UserPreferences every time ANY preference changes
 *     // .catch handles the case where the file is corrupted — falls back to empty prefs
 *     val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
 *         .catch { exception ->
 *             if (exception is IOException) emit(emptyPreferences())
 *             else throw exception
 *         }
 *         .map { prefs -> prefs.toUserPreferences() }  // Converts raw prefs to our data class
 *
 *     // Convenience Flows for observing individual values
 *     val darkModeFlow: Flow<Boolean> = userPreferencesFlow.map { it.darkModeEnabled }
 *
 *     // Write functions — 'suspend' means they run off the main thread
 *     // dataStore.edit is an atomic transaction — either all changes save or none do
 *     suspend fun setDailyCalorieTarget(calories: Int) {
 *         dataStore.edit { it[PreferencesKeys.DAILY_CALORIE_TARGET] = calories }
 *     }
 *
 *     suspend fun setDarkModeEnabled(enabled: Boolean) {
 *         dataStore.edit { it[PreferencesKeys.DARK_MODE_ENABLED] = enabled }
 *     }
 *
 *     // Private helper that converts raw DataStore Preferences to our clean data class
 *     private fun Preferences.toUserPreferences() = UserPreferences(
 *         dailyCalorieTarget = this[PreferencesKeys.DAILY_CALORIE_TARGET] ?: 2000,
 *         // The ?: operator means "if null, use this default instead"
 *         preferredDiet = this[PreferencesKeys.PREFERRED_DIET] ?: "",
 *         darkModeEnabled = this[PreferencesKeys.DARK_MODE_ENABLED] ?: false,
 *         // ... etc
 *     )
 * }
 * ```
 *
 * ---
 *
 * ## `data/repository/RepositoryInterfaces.kt`
 *
 * **What it is:** Contracts (interfaces) that define WHAT each repository can do,
 * without saying HOW.
 * This separation means the rest of the app doesn't care if data comes from the network
 * or the database.
 *
 * ```kotlin
 * // An interface is like a job description — it says what the employee must do
 * // but not how they do it. The actual implementation is in RepositoryImpls.kt
 *
 * interface RecipeRepository {
 *     // Returns a Flow so the UI automatically updates when data changes
 *     // Result<T> wraps the data in either Result.success(data) or Result.failure(error)
 *     fun getRandomRecipes(): Flow<Result<List<RecipeEntity>>>
 *     fun searchRecipesRemote(query: String): Flow<Result<List<RecipeEntity>>>
 *     fun searchRecipesLocal(query: String): Flow<List<RecipeEntity>>
 *     fun getRecipeById(id: Int): Flow<Result<RecipeEntity>>
 *     fun getFavoriteRecipes(): Flow<List<RecipeEntity>>
 *     suspend fun setFavorite(id: Int, isFavorite: Boolean)
 *     suspend fun syncRecipes(): Result<Unit>  // Unit = "no meaningful return value"
 * }
 * ```
 *
 * ---
 *
 * ## `data/repository/RecipeRepositoryImpl.kt`
 *
 * **What it is:** The actual implementation of the RecipeRepository.
 * This is where the offline-first logic lives.
 *
 * ```kotlin
 * class RecipeRepositoryImpl(
 *     private val apiService: SpoonacularApiService,
 *     private val recipeDao: RecipeDao
 * ) : RecipeRepository {
 *
 *     // OFFLINE-FIRST PATTERN explained:
 *     // Step 1: Read from Room immediately → emit to UI (instant display)
 *     // Step 2: Call the network in the background
 *     // Step 3: Save fresh data to Room → emit again (UI updates silently)
 *     // Step 4: If network fails AND no cache exists → emit error
 *
 *     override fun getRandomRecipes(): Flow<Result<List<RecipeEntity>>> = flow {
 *         // .first() takes just the current snapshot from the database Flow
 *         // Without .first(), we'd be inside a collect loop forever
 *         val cached = recipeDao.getAllRecipes().first()
 *
 *         // Emit cache right away so the UI has something to show immediately
 *         if (cached.isNotEmpty()) emit(Result.success(cached))
 *
 *         try {
 *             // Fetch fresh data from network
 *             val fresh = apiService.getRandomRecipes(number = 20).recipes.map { it.toEntity() }
 *             recipeDao.insertRecipes(fresh)      // Cache in Room
 *             emit(Result.success(fresh))          // Emit fresh data
 *         } catch (e: Exception) {
 *             // Only show error if we had nothing to show from cache
 *             if (cached.isEmpty()) emit(Result.failure(e))
 *             // If cache existed, user already sees data — silently swallow network error
 *         }
 *     }.catch { e -> emit(Result.failure(e)) }  // Catches any unexpected errors in the flow
 * }
 * ```
 *
 * ---
 *
 * ## `data/worker/SyncWorker.kt`
 *
 * **What it is:** A background task managed by WorkManager.
 * Runs even if the app is closed,
 * syncing fresh recipe data when the device connects to the internet.
 *
 * ```kotlin
 * class SyncWorker(
 *     context: Context,
 *     workerParams: WorkerParameters,
 *     // Dependencies are injected by SyncWorkerFactory — no need to cast Application
 *     private val recipeRepository: RecipeRepository,
 *     private val preferencesRepository: PreferencesRepository
 * ) : CoroutineWorker(context, workerParams) {
 *     // CoroutineWorker means doWork() can use suspend functions
 *
 *     override suspend fun doWork(): Result {
 *         return try {
 *             val syncResult = recipeRepository.syncRecipes()
 *             if (syncResult.isSuccess) {
 *                 // Record the time of successful sync in DataStore
 *                 preferencesRepository.updateLastSyncTimestamp(System.currentTimeMillis())
 *                 Result.success()  // Tell WorkManager "job done"
 *             } else {
 *                 Result.retry()    // Tell WorkManager "try again later"
 *             }
 *         } catch (e: Exception) {
 *             // runAttemptCount tracks how many times this worker has been retried
 *             if (runAttemptCount < 3) Result.retry() else Result.failure()
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `data/worker/SyncScheduler.kt`
 *
 * **What it is:** Registers the periodic sync job with WorkManager. Called once at app startup.
 *
 * ```kotlin
 * object SyncScheduler {
 *
 *     fun schedule(context: Context) {
 *         // Constraints define conditions that must be met before the worker runs
 *         val constraints = androidx.work.Constraints.Builder()
 *             .setRequiredNetworkType(NetworkType.CONNECTED) // Only run when online
 *             .build()
 *
 *         val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(
 *             repeatInterval = 1L,
 *             repeatIntervalTimeUnit = TimeUnit.HOURS  // Run at most once per hour
 *         )
 *             .setConstraints(constraints)
 *             .setBackoffCriteria(
 *                 BackoffPolicy.EXPONENTIAL,  // Wait 15min, then 30min, then 60min on failure
 *                 15L, TimeUnit.MINUTES
 *             )
 *             .build()
 *
 *         WorkManager.getInstance(context).enqueueUniquePeriodicWork(
 *             "MenuApp_RecipeSync",           // Unique name prevents duplicate jobs
 *             ExistingPeriodicWorkPolicy.KEEP, // If already scheduled, don't replace it
 *             syncRequest
 *         )
 *     }
 * }
 * ```
 *
 * ---
 *
 * # 🧩 Domain Layer
 *
 * ---
 *
 * ## `domain/model/DomainModels.kt`
 *
 * **What it is:** Pure Kotlin data classes that represent the app's core concepts.
 * These have NO Android imports — they could run on any Kotlin platform.
 *
 * ```kotlin
 * // This is what a Recipe looks like INSIDE the app
 * // (Different from RecipeEntity which is the DB version,
 * //  and RecipeDetailDto which is the network version)
 * data class Recipe(
 *     val id: Int,
 *     val title: String,
 *     // ... all the recipe fields
 *     val cuisines: List<String>,     // Notice: this is a real List<String>, not a JSON string
 *     val isFavorite: Boolean = false
 * )
 *
 * // MealSlot is an enum — a fixed set of named options
 * enum class MealSlot(val label: String) {
 *     BREAKFAST("Breakfast"),
 *     LUNCH("Lunch"),
 *     DINNER("Dinner");
 *
 *     companion object {
 *         // Converts database integer (1,2,3) to enum value
 *         fun fromInt(slot: Int) = when (slot) {
 *             1 -> BREAKFAST
 *             2 -> LUNCH
 *             else -> DINNER  // Anything else becomes Dinner
 *         }
 *     }
 * }
 *
 * // Resource is a "sealed class" — like an enum but each option can hold different data
 * // Used to represent the three states any data-loading operation can be in
 * sealed class Resource<out T> {
 *     data class Success<T>(val data: T) : Resource<T>()   // Has data
 *     data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()  // Has error message
 *     data object Loading : Resource<Nothing>()             // Still loading
 * }
 * ```
 *
 * > 💡 **Why three versions of Recipe?**
 * `RecipeDetailDto` = raw network JSON shape.
 * `RecipeEntity` = database storage shape.
 * `Recipe` = clean app shape.
 * Each layer transforms the data into its ideal format for that layer's purpose.
 *
 * ---
 *
 * ## `domain/mapper/DomainMappers.kt`
 *
 * **What it is:**
 * Extension functions that convert between the three "versions" of data — database entities,
 * network DTOs, and domain models.
 *
 * ```kotlin
 * private val json = Json { ignoreUnknownKeys = true }
 *
 * // Extension function — adds toDomain() method to RecipeEntity
 * // Called like: myRecipeEntity.toDomain()
 * fun RecipeEntity.toDomain(): Recipe = Recipe(
 *     id = id,
 *     title = title,
 *     // cuisines is stored as JSON string '["Italian"]' in the DB
 *     // json.decodeFromString converts it back to List<String>
 *     cuisines = json.decodeFromString(cuisines),
 *     dishTypes = json.decodeFromString(dishTypes),
 *     diets = json.decodeFromString(diets),
 *     isFavorite = isFavorite,
 *     // ... all other fields map directly
 * )
 *
 * fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
 *     id = id,
 *     // json.encodeToString converts List<String> to '["Italian"]' for DB storage
 *     cuisines = json.encodeToString(cuisines),
 *     // ...
 * )
 *
 * // Converts DataStore preferences to clean domain AppPreferences
 * fun UserPreferences.toDomain(): AppPreferences = AppPreferences(
 *     preferredDiet = Diet.fromApiValue(preferredDiet),  // String → Diet enum
 *     // Split comma-separated string "onions,garlic" into list ["onions", "garlic"]
 *     excludedIngredients = excludedIngredients
 *         .split(",")
 *         .map { it.trim() }         // Remove spaces from each item
 *         .filter { it.isNotBlank() } // Remove empty entries
 * )
 * ```
 *
 * ---
 *
 * ## `domain/util/NetworkMonitor.kt`
 *
 * **What it is:**
 * Watches the device's network connection and emits updates as a Flow.
 * Like a live network status indicator.
 *
 * ```kotlin
 * class NetworkMonitor(context: Context) {
 *
 *     private val connectivityManager =
 *         context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
 *
 *     // callbackFlow converts Android's callback-based API into a Kotlin Flow
 *     val networkStatus: Flow<NetworkStatus> = callbackFlow {
 *         val callback = object : ConnectivityManager.NetworkCallback() {
 *             // Called by Android when network becomes available
 *             override fun onAvailable(network: Network) {
 *                 trySend(NetworkStatus.Available)  // Push value into the flow
 *             }
 *             // Called when network is lost
 *             override fun onLost(network: Network) {
 *                 trySend(NetworkStatus.Unavailable)
 *             }
 *         }
 *
 *         // Emit the CURRENT state immediately before any callbacks fire
 *         // (Otherwise the flow would be silent until network state changes)
 *         val initialStatus = if (isCurrentlyOnline()) NetworkStatus.Available
 *                             else NetworkStatus.Unavailable
 *         trySend(initialStatus)
 *
 *         connectivityManager.registerNetworkCallback(request, callback)
 *
 *         // awaitClose runs when the Flow is cancelled (e.g. screen closes)
 *         // Always unregister callbacks to prevent memory leaks
 *         awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
 *     }.distinctUntilChanged()  // Only emit when the status CHANGES (not on every check)
 *
 *     // Simpler boolean version for ViewModels that just need true/false
 *     val isOnline: Flow<Boolean> = networkStatus.map { it is NetworkStatus.Available }
 *
 *     // Synchronous check for workers where you need an immediate answer
 *     fun isCurrentlyOnline(): Boolean {
 *         val network = connectivityManager.activeNetwork ?: return false
 *         val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
 *         return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
 *                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
 *         // VALIDATED means internet is actually reachable, not just connected to a WiFi with no internet
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `domain/usecase/SearchRecipesUseCase.kt`
 *
 * **What it is:**
 * The heart of the offline-first search feature.
 * Routes the search to either the network or local database depending on connectivity.
 *
 * ```kotlin
 * class SearchRecipesUseCase(
 *     private val recipeRepository: RecipeRepository,
 *     private val networkMoni
 *     tor: NetworkMonitor
 * ) {
 *     // 'operator fun invoke' means you can call this like a function: searchUseCase(query)
 *     operator fun invoke(searchQuery: SearchQuery): Flow<Resource<List<Recipe>>> =
 *         // flatMapLatest: whenever isOnline changes, cancel the current search and start a new one
 *         // This means if you go offline mid-search, it automatically switches to local search
 *         networkMonitor.isOnline.flatMapLatest { isOnline ->
 *             if (isOnline) searchOnline(searchQuery)
 *             else searchOffline(searchQuery.query)
 *         }
 *
 *     private fun searchOnline(searchQuery: SearchQuery): Flow<Resource<List<Recipe>>> = flow {
 *         emit(Resource.Loading)  // Tell UI "we're working on it"
 *         recipeRepository.searchRecipesRemote(searchQuery.query).collect { result ->
 *             result.fold(
 *                 onSuccess = { entities ->
 *                     // Map each entity to domain model and emit success
 *                     emit(Resource.Success(entities.map { it.toDomain() }))
 *                 },
 *                 onFailure = { error ->
 *                     emit(Resource.Error(error.message ?: "Search failed", error))
 *                 }
 *             )
 *         }
 *     }
 *
 *     private fun searchOffline(query: String): Flow<Resource<List<Recipe>>> =
 *         // Local FTS5 search — no Loading state needed, Room is instant
 *         recipeRepository.searchRecipesLocal(query).map { entities ->
 *             Resource.Success(entities.map { it.toDomain() }) as Resource<List<Recipe>>
 *         }
 * }
 * ```
 *
 * ---
 *
 * # 💉 DI Layer (Dependency Injection)
 *
 * ---
 *
 * ## `di/AppContainer.kt`
 *
 * **What it is:**
 * The "wiring diagram" for the whole app.
 * Creates every object the app needs and connects them together.
 * Like a factory floor manager who knows which tools to give each worker.
 *
 * ```kotlin
 * class AppContainer(context: Context) {
 *
 *     private val appContext = context.applicationContext
 *
 *     // ── Infrastructure — built once, shared everywhere ─────────────────────────
 *
 *     // 'by lazy' = only created when first accessed, then reused
 *     val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
 *
 *     private val apiService by lazy { NetworkClient.create() }
 *
 *     private val userPreferencesDataStore by lazy { UserPreferencesDataStore(appContext) }
 *
 *     val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(appContext) }
 *
 *     // ── Repositories — each gets the dependencies it needs ─────────────────────
 *
 *     val recipeRepository by lazy {
 *         RecipeRepositoryImpl(
 *             apiService = apiService,           // For network calls
 *             recipeDao = database.recipeDao()   // For database access
 *         )
 *     }
 *
 *     val favoritesRepository by lazy {
 *         FavoritesRepositoryImpl(favoriteDao = database.favoriteDao())
 *     }
 *
 *     val preferencesRepository by lazy {
 *         PreferencesRepositoryImpl(dataStore = userPreferencesDataStore)
 *     }
 *
 *     // ── Use Cases — each gets the repositories it needs ───────────────────────
 *
 *     val searchRecipesUseCase by lazy {
 *         SearchRecipesUseCase(recipeRepository, networkMonitor)
 *     }
 *
 *     val toggleFavoriteUseCase by lazy {
 *         ToggleFavoriteUseCase(favoritesRepository, recipeRepository)
 *     }
 *     // ... all other use cases
 * }
 * ```
 *
 * > 💡 **Why lazy?** If you open the app but never search,
 * `searchRecipesUseCase` is never created.
 * `by lazy` saves memory by only creating objects that are actually used.
 *
 * ---
 *
 * ## `di/ViewModelFactory.kt`
 *
 * **What it is:**
 * A generic factory that creates ViewModels with custom constructor parameters.
 * Without this, ViewModels can only be created with no-argument constructors.
 *
 * ```kotlin
 * // <VM : ViewModel> means "VM can be any class that extends ViewModel"
 * class ViewModelFactory<VM : ViewModel>(
 *     private val creator: () -> VM  // A lambda that creates the ViewModel
 * ) : ViewModelProvider.Factory {
 *
 *     @Suppress("UNCHECKED_CAST")  // Safe cast since we control the creator
 *     override fun <T : ViewModel> create(modelClass: Class<T>): T {
 *         return creator() as T
 *     }
 * }
 *
 * // Usage in a screen:
 * // viewModel(factory = ViewModelFactory {
 * //     HomeViewModel(container.getRandomRecipesUseCase, ...)
 * // })
 * ```
 *
 * ---
 *
 * ## `di/ContainerProvider.kt`
 *
 * **What it is:**
 * Makes `AppContainer` accessible anywhere in the Compose UI tree
 * without passing it manually through every function.
 *
 * ```kotlin
 * // CompositionLocal is like a "global variable" but scoped to the Compose tree
 * // Any composable below the provider can access it with LocalAppContainer.current
 * val LocalAppContainer = compositionLocalOf<AppContainer> {
 *     // This error is thrown if someone calls LocalAppContainer.current
 *     // without a CompositionLocalProvider above it in the tree
 *     error("No AppContainer provided. Did you forget CompositionLocalProvider at the root?")
 * }
 * ```
 *
 * ---
 *
 * # 🎨 UI Layer
 *
 * ---
 *
 * ## `ui/RecipeAppRoot.kt`
 *
 * **What it is:**
 * The root composable that sets everything up before showing any screens.
 *
 * ```kotlin
 * @Composable
 * fun RecipeAppRoot() {
 *     val context = LocalContext.current
 *     // Cast Application to MenuApp to access our container
 *     val container = (context.applicationContext as MenuApp).container
 *
 *     // Collect dark mode preference as a State so recomposition happens when it changes
 *     val prefs by container.getUserPreferencesUseCase().collectAsState(initial = null)
 *     val darkMode = prefs?.darkModeEnabled ?: false
 *
 *     // CompositionLocalProvider makes 'container' available to ALL child composables
 *     // without needing to pass it as a parameter through every function
 *     CompositionLocalProvider(LocalAppContainer provides container) {
 *         MenuAppTheme(darkTheme = darkMode) {  // Applies theme (colors, typography)
 *             AppNavHost()                       // Shows the navigation + all screens
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/navigation/Screen.kt`
 *
 * **What it is:** Defines all the routes (URLs) for navigating between screens.
 *
 * ```kotlin
 * // sealed class means only the classes defined inside here can extend Screen
 * // This gives us compile-time safety — the compiler knows every possible screen
 * sealed class Screen(val route: String) {
 *
 *     object Home : Screen("home")           // Route = "home"
 *     object Search : Screen("search")
 *     object Favorites : Screen("favorites")
 *     object MealPlan : Screen("meal_plan")
 *     object Settings : Screen("settings")
 *
 *     object RecipeDetail : Screen("recipe_detail/{recipeId}") {
 *         // {recipeId} is a placeholder — replaced by the actual ID when navigating
 *         const val ARG_RECIPE_ID = "recipeId"
 *
 *         // Creates the actual route string: "recipe_detail/12345"
 *         fun createRoute(recipeId: Int) = "recipe_detail/$recipeId"
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/navigation/AppNavHost.kt`
 *
 * **What it is:** The navigation controller.
 * Defines which screen appears for each route and manages the bottom navigation bar.
 *
 * ```kotlin
 * @Composable
 * fun AppNavHost() {
 *     val navController = rememberNavController()  // Remembers navigation state across recompositions
 *     val container = LocalAppContainer.current    // Get our DI container
 *
 *     Scaffold(
 *         bottomBar = {
 *             // Only show bottom bar on main screens, not on detail screen
 *             if (showBottomBar) {
 *                 NavigationBar {
 *                     navItems.forEach { item ->
 *                         NavigationBarItem(
 *                             selected = /* is this the current screen? */,
 *                             onClick = {
 *                                 navController.navigate(item.screen.route) {
 *                                     // popUpTo prevents a huge back stack building up
 *                                     // when tapping bottom nav tabs multiple times
 *                                     popUpTo(navController.graph.findStartDestination().id) {
 *                                         saveState = true  // Remember scroll position etc.
 *                                     }
 *                                     launchSingleTop = true  // Don't create duplicate screens
 *                                     restoreState = true     // Restore saved state
 *                                 }
 *                             }
 *                         )
 *                     }
 *                 }
 *             }
 *         }
 *     ) { innerPadding ->
 *         // NavHost maps routes to composables
 *         NavHost(navController, startDestination = Screen.Home.route) {
 *
 *             composable(Screen.Home.route) {
 *                 // Create ViewModel with our factory, injecting use cases from container
 *                 val vm: HomeViewModel = viewModel(factory = ViewModelFactory {
 *                     HomeViewModel(
 *                         container.getRandomRecipesUseCase,
 *                         container.toggleFavoriteUseCase,
 *                         container.observeConnectivityUseCase
 *                     )
 *                 })
 *                 HomeScreen(viewModel = vm, onRecipeClick = { id ->
 *                     navController.navigate(Screen.RecipeDetail.createRoute(id))
 *                 })
 *             }
 *
 *             // Detail screen with a typed argument
 *             composable(
 *                 route = Screen.RecipeDetail.route,       // "recipe_detail/{recipeId}"
 *                 arguments = listOf(navArgument(Screen.RecipeDetail.ARG_RECIPE_ID) {
 *                     type = NavType.IntType  // Tells Navigation this argument is an Int
 *                 })
 *             ) { backStackEntry ->
 *                 // Extract the recipeId from the route
 *                 val recipeId = backStackEntry.arguments?.getInt(Screen.RecipeDetail.ARG_RECIPE_ID)
 *                     ?: return@composable  // If no ID found, don't show anything
 *                 // ...
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/common/UiState.kt`
 *
 * **What it is:** Sealed classes that represent every possible state a screen can be in.
 *
 * ```kotlin
 * // HomeScreen can only ever be in one of these three states
 * sealed class HomeUiState {
 *     data object Loading : HomeUiState()                    // Showing spinner
 *     data class Success(val recipes: List<Recipe>) : HomeUiState()  // Showing recipes
 *     data class Error(val message: String) : HomeUiState()  // Showing error message
 * }
 *
 * // Search has more states because there are more scenarios
 * sealed class SearchUiState {
 *     data object Idle : SearchUiState()      // Nothing typed yet
 *     data object Loading : SearchUiState()   // Waiting for results
 *     data class Success(val results: List<Recipe>) : SearchUiState()
 *     data class Error(val message: String) : SearchUiState()
 *     data object Empty : SearchUiState()     // Search returned zero results
 * }
 * ```
 *
 * ---
 *
 * ## `ui/components/SharedComponents.kt`
 *
 * **What it is:** Reusable UI building blocks used across multiple screens.
 *
 * ```kotlin
 * // RecipeCard — the card shown in the feed and search results
 * @Composable
 * fun RecipeCard(
 *     recipe: Recipe,
 *     onClick: () -> Unit,           // Called when card is tapped
 *     onFavoriteToggle: (Boolean) -> Unit,  // Called when bookmark is tapped
 *     modifier: Modifier = Modifier  // Allows caller to customize size/position
 * ) {
 *     Card(
 *         onClick = onClick,
 *         shape = RoundedCornerShape(16.dp)
 *     ) {
 *         Box {
 *             // AsyncImage loads images from URLs asynchronously (won't freeze UI)
 *             AsyncImage(model = recipe.image, contentScale = ContentScale.Crop)
 *
 *             // Bookmark button overlaid on top-right of image
 *             IconButton(onClick = { onFavoriteToggle(!recipe.isFavorite) }) {
 *                 Icon(
 *                     // Shows filled bookmark if favorited, outline if not
 *                     imageVector = if (recipe.isFavorite) Icons.Filled.Bookmark
 *                                   else Icons.Filled.BookmarkBorder
 *                 )
 *             }
 *         }
 *         // Recipe title, cook time, cuisine, diet chips below the image
 *     }
 * }
 *
 * // OfflineBanner — the red bar that slides in when there's no internet
 * @Composable
 * fun OfflineBanner(isOffline: Boolean) {
 *     // AnimatedVisibility adds a slide animation when the banner appears/disappears
 *     AnimatedVisibility(
 *         visible = isOffline,
 *         enter = slideInVertically { -it },   // Slides in from above
 *         exit = slideOutVertically { -it }    // Slides back up when online again
 *     ) {
 *         Surface(color = MaterialTheme.colorScheme.errorContainer) {
 *             Row {
 *                 Icon(Icons.Filled.CloudOff)
 *                 Text("You're offline — showing cached results")
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/home/HomeViewModel.kt`
 *
 * **What it is:** Manages the state for the Home screen.
 * Fetches recipes, handles favorites, and tracks connectivity.
 *
 * ```kotlin
 * class HomeViewModel(
 *     private val getRandomRecipesUseCase: GetRandomRecipesUseCase,
 *     private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
 *     observeConnectivityUseCase: ObserveConnectivityUseCase
 * ) : ViewModel() {
 *
 *     private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
 *     val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
 *     // StateFlow is like a live data holder — UI collects it and redraws on change
 *     // asStateFlow() makes it read-only so only the ViewModel can change it
 *
 *     // SharingStarted.WhileSubscribed(5000) means:
 *     // Keep the flow active for 5 seconds after the last subscriber leaves
 *     // (e.g. screen rotation) to avoid re-fetching unnecessarily
 *     val isOnline: StateFlow<Boolean> = observeConnectivityUseCase()
 *         .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)
 *
 *     init { loadRecipes() }  // Load recipes when ViewModel is first created
 *
 *     fun loadRecipes() {
 *         viewModelScope.launch {  // Launch a coroutine tied to this ViewModel's lifecycle
 *             _uiState.value = HomeUiState.Loading
 *             getRandomRecipesUseCase().collect { resource ->
 *                 // When-expression handles every possible Resource state
 *                 _uiState.value = when (resource) {
 *                     is Resource.Loading -> HomeUiState.Loading
 *                     is Resource.Success -> HomeUiState.Success(resource.data)
 *                     is Resource.Error   -> HomeUiState.Error(resource.message)
 *                 }
 *             }
 *         }
 *     }
 *
 *     fun toggleFavorite(recipe: Recipe) {
 *         viewModelScope.launch {
 *             toggleFavoriteUseCase(recipe, !recipe.isFavorite)
 *             // Optimistic update — immediately flip the heart in the UI
 *             // without waiting for the database write to complete
 *             val current = (_uiState.value as? HomeUiState.Success)?.recipes ?: return@launch
 *             _uiState.value = HomeUiState.Success(
 *                 current.map { if (it.id == recipe.id) it.copy(isFavorite = !it.isFavorite) else it }
 *                 // .copy() creates a new Recipe with just isFavorite changed
 *             )
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/search/SearchViewModel.kt`
 *
 * **What it is:**
 * The most technically interesting ViewModel — implements debounced search
 * that automatically routes online/offline.
 *
 * ```kotlin
 * class SearchViewModel(
 *     private val searchRecipesUseCase: SearchRecipesUseCase,
 *     observeConnectivityUseCase: ObserveConnectivityUseCase
 * ) : ViewModel() {
 *
 *     private val _query = MutableStateFlow("")   // Holds the current text in the search box
 *     val query: StateFlow<String> = _query.asStateFlow()
 *
 *     // This chain of operators is the "debounced unified search pipeline":
 *     val uiState: StateFlow<SearchUiState> = _query
 *         .debounce(400L)           // Wait 400ms after typing stops before searching
 *                                   // Prevents firing an API call on every keystroke
 *         .distinctUntilChanged()   // If same query is emitted twice, ignore the duplicate
 *         .flatMapLatest { query -> // If a new query arrives, cancel the previous search
 *             if (query.isBlank()) {
 *                 flow { emit(SearchUiState.Idle) }  // Empty box = idle state
 *             } else {
 *                 // SearchRecipesUseCase decides online vs offline automatically
 *                 searchRecipesUseCase(SearchQuery(query)).map { resource ->
 *                     when (resource) {
 *                         is Resource.Loading -> SearchUiState.Loading
 *                         is Resource.Success -> {
 *                             if (resource.data.isEmpty()) SearchUiState.Empty
 *                             else SearchUiState.Success(resource.data)
 *                         }
 *                         is Resource.Error -> SearchUiState.Error(resource.message)
 *                     }
 *                 }
 *             }
 *         }
 *         .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState.Idle)
 *
 *     // Called every time the user types a character
 *     fun onQueryChange(newQuery: String) { _query.value = newQuery }
 *
 *     fun clearQuery() { _query.value = "" }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/settings/SettingsScreen.kt`
 *
 * **What it is:** The settings UI with toggles, dropdowns, and a slider — all backed by DataStore.
 *
 * ```kotlin
 * @Composable
 * fun SettingsScreen(viewModel: SettingsViewModel) {
 *     // collectAsState converts StateFlow to Compose State
 *     // The screen redraws automatically when preferences change
 *     val prefs by viewModel.preferences.collectAsState()
 *
 *     // Slider for calorie target
 *     Slider(
 *         value = prefs!!.dailyCalorieTarget.toFloat(),
 *         onValueChange = { viewModel.setCalorieTarget(it.toInt()) },
 *         valueRange = 1000f..4000f,   // Min and max values
 *         steps = 29                   // Number of discrete steps between min and max
 *     )
 *
 *     // Dropdown for diet selection using ExposedDropdownMenuBox (Material 3)
 *     ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
 *         OutlinedTextField(value = selected.displayName, readOnly = true)
 *         ExposedDropdownMenu(expanded = expanded) {
 *             Diet.entries.forEach { diet ->  // Loop through all Diet enum values
 *                 DropdownMenuItem(
 *                     text = { Text(diet.displayName) },
 *                     onClick = { onSelect(diet); expanded = false }
 *                 )
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * ---
 *
 * ## `ui/theme/MenuAppTheme.kt`
 *
 * **What it is:** Configures the app's visual styling using Material Design 3.
 *
 * ```kotlin
 * @Composable
 * fun MenuAppTheme(
 *     darkTheme: Boolean = isSystemInDarkTheme(),  // Follows system setting by default
 *     dynamicColor: Boolean = true,                // Uses wallpaper colors on Android 12+
 *     content: @Composable () -> Unit
 * ) {
 *     val colorScheme = when {
 *         // Android 12+ (API 31+): generate colors from the user's wallpaper
 *         dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
 *             if (darkTheme) dynamicDarkColorScheme(context)
 *             else dynamicLightColorScheme(context)
 *         }
 *         darkTheme -> DarkColors   // Static dark theme for older Android
 *         else      -> LightColors  // Static light theme for older Android
 *     }
 *
 *     MaterialTheme(
 *         colorScheme = colorScheme,
 *         content = content  // Everything inside MenuAppTheme gets these colors
 *     )
 * }
 * ```
 *
 * ---
 *
 * # 🔄 Data Flow Summary
 *
 * Here's how data travels through the app when you open the Home screen:
 *
 * ```
 * 1. MainActivity sets content → MenuAppRoot → AppNavHost → HomeScreen
 *
 * 2. HomeScreen creates HomeViewModel via ViewModelFactory
 *    (ViewModelFactory gets use cases from LocalAppContainer)
 *
 * 3. HomeViewModel.init calls loadRecipes()
 *    → calls GetRandomRecipesUseCase()
 *
 * 4. GetRandomRecipesUseCase calls RecipeRepository.getRandomRecipes()
 *
 * 5. RecipeRepositoryImpl (offline-first):
 *    a. Reads Room DB → emits cached recipes instantly (if any)
 *    b. Calls Spoonacular API in background
 *    c. Saves fresh data to Room DB
 *    d. Emits fresh recipes
 *
 * 6. Each emission travels back up:
 *    Repository → UseCase → ViewModel (as Resource<List<Recipe>>)
 *    ViewModel converts to HomeUiState.Success and updates _uiState
 *
 * 7. HomeScreen collects uiState via collectAsState()
 *    Jetpack Compose redraws the screen with the new data
 * ```
 *
 * ```
 * When user types in Search box:
 * User types → onQueryChange() → _query.value updates
 * → debounce(400ms) waits
 * → NetworkMonitor.isOnline checked
 * → Online: searchRecipesRemote() → Spoonacular API + cache to Room
 * → Offline: searchRecipesLocal() → Room FTS5 query
 * → Results flow back → SearchViewModel → SearchScreen redraws
 * ```
 *
 * ---
 *
 * *Documentation generated for MenuApp — Jetpack Compose recipe app using Spoonacular API*
 *
 *
 * @hide
 */