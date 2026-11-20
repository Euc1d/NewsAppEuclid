package com.example.newsappeuclid.domain.mapper

import com.example.newsappeuclid.domain.entity.Interval
import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.entity.RefreshConfig
import com.example.newsappeuclid.domain.entity.Settings

fun Int.toInterval(): Interval {
    return Interval.entries.first{ it.min == this }
}

fun Settings.toRefreshConfig(): RefreshConfig {
    return RefreshConfig(this.language, this.interval, this.wifiOnly)
}
