package com.example.pokedex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pokedex.ui.screens.detail.DetailRoute
import com.example.pokedex.ui.screens.favorites.FavoritesRoute
import com.example.pokedex.ui.screens.list.ListRoute

@Composable
fun AppNavHost() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "list") {
        composable("list") {
            ListRoute(
                onOpen = { name -> nav.navigate("detail/$name") },
                onFavorites = { nav.navigate("favorites") }
            )
        }
        composable("detail/{name}") { entry ->
            val name = entry.arguments?.getString("name").orEmpty()
            DetailRoute(name = name, onBack = { nav.popBackStack() })
        }
        composable("favorites") {
            FavoritesRoute(
                onOpen = { name -> nav.navigate("detail/$name") },
                onBack = { nav.popBackStack() }
            )
        }
    }
}