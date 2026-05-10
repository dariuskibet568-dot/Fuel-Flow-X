package  com.kibe.fuelflow.ui.navigation



// ======================= IMPORTS =======================
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import  com.kibe.fuelflow.ui.screens.addproduct.AddProductScreen
import  com.kibe.fuelflow.ui.screens.analytics.AnalyticsScreen
import  com.kibe.fuelflow.ui.screens.auth.LoginScreen
import  com.kibe.fuelflow.ui.screens.auth.RegisterScreen
import  com.kibe.fuelflow.ui.screens.dashboard.DashboardScreen
import  com.kibe.fuelflow.ui.screens.insights.InsightsScreen
import  com.kibe.fuelflow.ui.screens.inventory.InventoryScreen
import  com.kibe.fuelflow.ui.screens.pos.PosScreen
import  com.kibe.fuelflow.ui.screens.splash.SplashScreen

// ======================= NAV GRAPH =======================
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.DASHBOARD) {
            DashboardScreen(navController = navController)
        }
        composable(Routes.INVENTORY) {
            InventoryScreen(navController = navController)
        }
        composable(Routes.ADD_PRODUCT) {
            AddProductScreen(navController = navController)
        }
        composable(Routes.POS) {
            PosScreen(navController = navController)
        }
        composable(Routes.ANALYTICS) {
            AnalyticsScreen(navController = navController)
        }
        composable(Routes.INSIGHTS) {
            InsightsScreen(navController = navController)
        }
        composable(Routes.LOGIN) {
            LoginScreen(navController = navController)
        }
        composable(Routes.REGISTER) {
            RegisterScreen(navController = navController)
        }
        composable(Routes.SPLASH) {
            SplashScreen(navController = navController)
        }
    }
}