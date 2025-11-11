package com.example.legolist.DetailsPackage.model

data class SetsListViewState(
    val state: State = State.Loading
) {
    sealed interface State {
        object Loading : State
        data class Error(val error: String) : State
        data class Success(val data: List<DetailsUiModel>) : State
    }
}