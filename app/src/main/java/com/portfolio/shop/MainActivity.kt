package com.portfolio.shop
 import android.os.Bundle
 import androidx.activity.ComponentActivity
 import androidx.activity.compose.setContent
 import androidx.compose.foundation.layout.*
 import androidx.compose.foundation.lazy.*
 import androidx.compose.material3.*
 import androidx.compose.runtime.*
 import androidx.compose.ui.Modifier
 import androidx.compose.ui.graphics.Color
 import androidx.compose.ui.unit.dp
 import androidx.lifecycle.viewmodel.compose.viewModel
 import androidx.lifecycle.compose.collectAsStateWithLifecycle
 import androidx.lifecycle.ViewModel
 import androidx.lifecycle.viewModelScope
 import kotlinx.coroutines.flow.*
 import kotlinx.coroutines.launch
 import androidx.paging.*
import androidx.paging.compose.collectAsLazyPagingItems
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
 class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF245B78))) { Surface(Modifier.fillMaxSize()) { Screen() } } } }
 }
 @Composable fun Header(title:String, subtitle:String) { Column { Text(title,style=MaterialTheme.typography.headlineLarge); Text(subtitle,style=MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(16.dp)) } }
data class Product(val id:Int,val title:String,val price:Double)
 data class Page(val products:List<Product>,val total:Int)
 interface ShopApi { @GET("products") suspend fun products(@Query("limit") limit:Int,@Query("skip") skip:Int):Page }
 class ProductSource(private val api:ShopApi):PagingSource<Int,Product>() {
 override fun getRefreshKey(state:PagingState<Int,Product>):Int? = null
 override suspend fun load(params:LoadParams<Int>):LoadResult<Int,Product> = try { val offset=params.key?:0; val page=api.products(params.loadSize,offset); val next=offset+page.products.size; LoadResult.Page(page.products,null,if(next>=page.total || page.products.isEmpty()) null else next) } catch(e:kotlinx.coroutines.CancellationException){throw e} catch(e:Exception){LoadResult.Error(e)}
 }
 data class Cart(val items:Map<Int,Int> = emptyMap()) { fun add(id:Int)=copy(items=items+(id to ((items[id]?:0)+1))); fun remove(id:Int)=copy(items=items-id); val count get()=items.values.sum() }
 class ShopModel:ViewModel(){ private val api=Retrofit.Builder().baseUrl("https://dummyjson.com/").addConverterFactory(GsonConverterFactory.create()).build().create(ShopApi::class.java)
 val products=Pager(PagingConfig(pageSize=20,enablePlaceholders=false)){ProductSource(api)}.flow.cachedIn(viewModelScope)
 private val _cart=MutableStateFlow(Cart()); val cart=_cart.asStateFlow(); fun add(id:Int){_cart.update{it.add(id)}}; fun clear(){_cart.value=Cart()} }
 @Composable fun Screen(vm:ShopModel=viewModel()){ val cart by vm.cart.collectAsStateWithLifecycle(); val products=vm.products.collectAsLazyPagingItems()
 Column(Modifier.fillMaxSize().padding(20.dp)){Header("ShopHub","Browse the live product catalogue"); Row { Text("Cart: ${cart.count} items",Modifier.weight(1f)); TextButton(onClick=vm::clear){Text("Clear cart")} }
 LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){items(products.itemCount){i-> products[i]?.let{p-> ElevatedCard { Row(Modifier.fillMaxWidth().padding(16.dp)){Column(Modifier.weight(1f)){Text(p.title,style=MaterialTheme.typography.titleMedium);Text("$"+p.price)}; Button(onClick={vm.add(p.id)}){Text("Add (${cart.items[p.id]?:0})")} } } } }; item { when(val state=products.loadState.append){is LoadState.Loading->CircularProgressIndicator();is LoadState.Error->TextButton(onClick={products.retry()}){Text("Retry loading")};else->Unit} } }
 when(products.loadState.refresh){is LoadState.Loading->CircularProgressIndicator();is LoadState.Error->Button(onClick={products.retry()}){Text("Network error — retry")};else->Unit} } }

