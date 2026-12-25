package com.kaguya.comicsviewer.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * 通过 @AndroidEntryPoint Activity 的 Hilt 默认工厂获取 ViewModel。
 * 不依赖 androidx.hilt.navigation-compose，避免引入 navigation-compose。
 */
@Composable
inline fun <reified VM : ViewModel> kaguyaHiltViewModel(): VM {
    val owner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner provided"
    }
    val factory = (LocalContext.current as? ComponentActivity)?.defaultViewModelProviderFactory
    return if (factory != null) {
        viewModel(modelClass = VM::class.java, viewModelStoreOwner = owner, factory = factory)
    } else {
        viewModel()
    }
}
