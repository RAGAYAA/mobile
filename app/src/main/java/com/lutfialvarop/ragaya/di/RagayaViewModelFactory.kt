package com.lutfialvarop.ragaya.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lutfialvarop.ragaya.data.repository.RagayaRepository
import com.lutfialvarop.ragaya.ui.explore.ExploreViewModel
import com.lutfialvarop.ragaya.ui.fittingroom.FittingRoomViewModel
import com.lutfialvarop.ragaya.ui.login.LoginViewModel
import com.lutfialvarop.ragaya.ui.setting.ProfileViewModel
import com.lutfialvarop.ragaya.ui.stylist.StylistViewModel
import com.lutfialvarop.ragaya.ui.wardrobe.WardrobeViewModel

class RagayaViewModelFactory(
    private val repository: RagayaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(repository) as T
            modelClass.isAssignableFrom(ExploreViewModel::class.java) ->
                ExploreViewModel(repository) as T
            modelClass.isAssignableFrom(WardrobeViewModel::class.java) ->
                WardrobeViewModel(repository) as T
            modelClass.isAssignableFrom(StylistViewModel::class.java) ->
                StylistViewModel(repository) as T
            modelClass.isAssignableFrom(FittingRoomViewModel::class.java) ->
                FittingRoomViewModel(repository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}