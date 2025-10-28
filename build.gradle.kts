// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // FIX: Updated the Google Services plugin version to 4.4.2 (or latest compatible)
    id("com.google.gms.google-services") version "4.4.2" apply false
}
