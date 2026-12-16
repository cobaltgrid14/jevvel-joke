package com.sednuzo8.qedcun.domain.repository

import com.sednuzo8.qedcun.domain.model.Progress
import com.sednuzo8.qedcun.domain.model.RunResult

interface ProgressRepository {

    fun progress(): Progress

    fun record(result: RunResult): Progress
}
