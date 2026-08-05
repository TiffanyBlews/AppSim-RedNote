package com.example.rednote_sim.presentation.profileedit

import com.example.rednote_sim.data.model.User

interface ProfileEditContract {
    interface View {
        fun showUserProfile(user: User)
        fun showLoading(isLoading: Boolean)
        fun showError(message: String)
        fun showSuccess(message: String)
        fun navigateBack()
        fun navigateToBlank(title: String)
    }

    interface Presenter {
        fun attachView(view: View)
        fun detachView()
        fun loadUserProfile()
        fun updateProfile(user: User)
        fun onBackPressed()
        fun onPreviewClicked()
        fun onAvatarEditClicked()
        fun onNameEditClicked()
        fun onRedBookIdEditClicked()
        fun onBackgroundEditClicked()
        fun onBioEditClicked()
        fun onGenderEditClicked()
        fun onBirthdayEditClicked()
        fun onLocationEditClicked()
        fun onProfessionEditClicked()
        fun onSchoolEditClicked()
        fun onOriginalInfoEditClicked()
    }
}
