package com.github.slavikjunior.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.github.slavikjunior.database.common.CoursesDatabase
import com.github.slavikjunior.database.common.TypeConverter
import com.github.slavikjunior.database.dao.FavoriteCourseDao
import com.github.slavikjunior.di.ApplicationContext
import com.github.slavikjunior.di.CoreDiComponent
import com.github.slavikjunior.di.DispatcherIO
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.serialization.json.Json
import javax.inject.Scope
import kotlin.jvm.java

@Scope
internal annotation class CoreDatabaseScope

@Component(
    modules = [CoreDatabaseModule::class],
    dependencies = [CoreDiComponent::class]
)
@CoreDatabaseScope
interface CoreDatabaseComponent {

    val favoriteCourseDao: FavoriteCourseDao

    @Component.Builder
    interface Builder {
        fun coreDiComponent(coreDiComponent: CoreDiComponent): Builder
        @BindsInstance fun json(json: Json): Builder
        @BindsInstance fun applicationContext(@ApplicationContext context: Context): Builder
        fun build(): CoreDatabaseComponent
    }
}

@Module
internal object CoreDatabaseModule {

    @[Provides CoreDatabaseScope]
    fun provideCoffeeShopDatabase(
        typeConverter: TypeConverter,
        @DispatcherIO dispatcher: CoroutineDispatcher,
        @ApplicationContext context: Context
    ): CoursesDatabase = Room.databaseBuilder(
        context = context,
        klass = CoursesDatabase::class.java,
        name = CoursesDatabase.COURSES_DATABASE_NAME
    )
        .addTypeConverter(typeConverter)
        .setQueryCoroutineContext(dispatcher)
        .setJournalMode(journalMode = RoomDatabase.JournalMode.AUTOMATIC)
        .build()

    @[Provides CoreDatabaseScope]
    fun provideFavoriteCourseDao(db: CoursesDatabase): FavoriteCourseDao = db.favoriteCourseDao()
}
