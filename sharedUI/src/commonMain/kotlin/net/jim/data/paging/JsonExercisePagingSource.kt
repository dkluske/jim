package net.jim.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import net.jim.data.models.JsonExerciseType
import net.jim.data.table.JsonExerciseTable

class JsonExercisePagingSource(
    val jsonExerciseTable: JsonExerciseTable,
    val searchQuery: String
) : PagingSource<Int, JsonExerciseType>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, JsonExerciseType> {
        return try {
            val offset = params.key ?: 0

            val result = jsonExerciseTable.searchByNamePaged(
                name = "%$searchQuery%",
                pageSize = params.loadSize,
                offset = offset
            )

            LoadResult.Page(
                data = result,
                prevKey = if (offset == 0) null else (offset - params.loadSize).coerceAtLeast(0),
                nextKey = if (result.size < params.loadSize) null else offset + result.size
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, JsonExerciseType>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.let { page ->
                page.prevKey?.plus(page.data.size)
                    ?: page.nextKey?.minus(page.data.size)
            }
        }
    }
}
