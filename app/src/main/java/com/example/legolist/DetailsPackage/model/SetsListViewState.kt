package com.example.legolist.DetailsPackage.model

data class SetsListViewState(
    val listState: State = State.Loading,
    val filter: List<DetailsListFilter> = DetailsListFilter.entries,
    val currentFilter: DetailsListFilter = DetailsListFilter.ALL
) {
    sealed interface State {
        object Loading : State
        object LoadingFromCache : State
        data class Error(val error: String) : State
        data class Success(val data: List<DetailsUiModel>) : State
    }
}

enum class DetailsListFilter(val text: String){
    ALL("ALL"),
    FAVORITES("FAVORITES")
}
