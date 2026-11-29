package io.allitov.bugs.di

import io.allitov.bugs.network.CbrMetalsApi
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** Сеть: Retrofit-API котировок драгоценных металлов ЦБ РФ. */
val networkModule = module {

    /** Единственный экземпляр API на всё приложение. */
    single { CbrMetalsApi.create(androidContext()) }
}
