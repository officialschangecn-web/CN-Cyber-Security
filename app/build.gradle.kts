plugins {
    // আপনার বিদ্যমান plugins অপরিবর্তিত রাখুন
}

android {
    // আপনার বিদ্যমান namespace,
    // compileSdk এবং defaultConfig অপরিবর্তিত রাখুন

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
