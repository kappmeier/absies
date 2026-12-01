package de.kappmeier.absies

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class Hilt needs to generate the dependency graph.
 */
@HiltAndroidApp
class AbsiesApplication : Application()
