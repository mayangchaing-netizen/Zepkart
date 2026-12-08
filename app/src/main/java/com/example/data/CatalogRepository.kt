package com.example.data

import com.example.model.CartItem
import com.example.model.DeliveryAddress
import com.example.model.LocalShop
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductVisualType
import com.example.model.ProductWeightOption
import com.example.model.PromoCoupon
import com.example.model.ServiceableZone
import com.example.model.WhatsAppCallLog
import com.example.model.WhatsAppContact

object CatalogRepository {

    val shops: List<LocalShop> = listOf(
        LocalShop(
            id = "shop_milon",
            name = "Milon Shop",
            area = "Chittmorom Boro Para",
            specialty = "Tomato, Garlic, Onion, Eggs",
            etaMinutes = 9,
            rating = 4.9,
            accentHex = 0xFF0C831F
        ),
        LocalShop(
            id = "shop_joynal",
            name = "Joynal Shop",
            area = "Chittmorom Bazar",
            specialty = "Chips, Cooking Oil, Masala",
            etaMinutes = 11,
            rating = 4.8,
            accentHex = 0xFFD97706
        ),
        LocalShop(
            id = "shop_hub",
            name = "Chittmorom Hub",
            area = "Boro Para Express",
            specialty = "Dairy, Care & Household",
            etaMinutes = 10,
            rating = 4.8,
            accentHex = 0xFF0369A1
        )
    )

    val serviceableZones: List<ServiceableZone> = listOf(
        ServiceableZone(
            pinCode = "4530",
            areaName = "Chittmorom Boro Para",
            city = "Kaptai, Rangamati",
            darkStoreName = "Chittmorom Boro Para Hub #01",
            etaMinutes = 10,
            distanceKm = 0.7,
            activeRidersNearby = 12
        ),
        ServiceableZone(
            pinCode = "1212",
            areaName = "Gulshan-2 Circle",
            city = "Dhaka, BD",
            darkStoreName = "Gulshan Express Hub #11",
            etaMinutes = 10,
            distanceKm = 0.9,
            activeRidersNearby = 16
        ),
        ServiceableZone(
            pinCode = "1205",
            areaName = "Dhanmondi 27",
            city = "Dhaka, BD",
            darkStoreName = "Dhanmondi Rapid Hub #14",
            etaMinutes = 11,
            distanceKm = 1.2,
            activeRidersNearby = 13
        ),
        ServiceableZone(
            pinCode = "560038",
            areaName = "Indiranagar 100ft Rd",
            city = "Bengaluru",
            darkStoreName = "Indiranagar Micro-Hub #04",
            etaMinutes = 9,
            distanceKm = 0.8,
            activeRidersNearby = 14
        ),
        ServiceableZone(
            pinCode = "400050",
            areaName = "Bandra West, Pali Hill",
            city = "Mumbai",
            darkStoreName = "Bandra Dark Store #07",
            etaMinutes = 10,
            distanceKm = 0.9,
            activeRidersNearby = 18
        ),
        ServiceableZone(
            pinCode = "110001",
            areaName = "Connaught Place",
            city = "New Delhi",
            darkStoreName = "CP Rapid Store #03",
            etaMinutes = 11,
            distanceKm = 1.1,
            activeRidersNearby = 12
        )
    )

    val trendingSearchTerms: List<String> = listOf(
        "Tomato", "Garlic", "Onion", "Eggs", "Chips", "Oil", "Masala", "Milk"
    )

    val coupons: List<PromoCoupon> = listOf(
        PromoCoupon(
            code = "ZAP50",
            title = "Flat ৳50 OFF",
            description = "Valid on orders ৳299 and above",
            minOrderAmount = 299,
            flatDiscount = 50
        ),
        PromoCoupon(
            code = "FRESH15",
            title = "15% OFF up to ৳75",
            description = "Valid on orders ৳199 and above",
            minOrderAmount = 199,
            percentDiscount = 15,
            maxDiscountCap = 75
        ),
        PromoCoupon(
            code = "SUPER100",
            title = "Flat ৳100 OFF",
            description = "Mega basket saver on orders ৳599+",
            minOrderAmount = 599,
            flatDiscount = 100
        )
    )

    val initialProducts: List<Product> = listOf(
        // Milon Shop & Joynal Shop Local Essentials (৳10 to under ৳100)
        Product(
            id = "p_tomato_deshi",
            name = "Fresh Red Tomato (Deshi)",
            brand = "Milon Fresh",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "500g",
            mrp = 45,
            price = 35,
            stockCount = 20,
            isFlashDeal = true,
            rating = 4.9,
            ratingCount = "1.4k",
            nutritionOrUsage = "18 kcal / 100g • Rich in Vitamin C & Lycopene. Handpicked morning batch.",
            description = "Juicy red deshi tomatoes sorted fresh daily at Milon Shop, Chittmorom Boro Para.",
            shelfLife = "4 days",
            originInfo = "Local Kaptai harvest",
            visualType = ProductVisualType.TOMATO,
            badgeText = "MILON SPECIAL",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 20, mrp = 25),
                ProductWeightOption("500g", price = 35, mrp = 45),
                ProductWeightOption("1kg", price = 65, mrp = 85)
            )
        ),
        Product(
            id = "p_garlic",
            name = "Deshi Garlic (Roshun)",
            brand = "Milon Fresh",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "250g",
            mrp = 80,
            price = 65,
            stockCount = 15,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "920",
            nutritionOrUsage = "Aromatic firm cloves • Natural Allicin & antioxidants for everyday curries.",
            description = "Dry-cured pungent deshi garlic bulbs packed cleanly for quick kitchen prep.",
            shelfLife = "21 days",
            originInfo = "Sorted at Milon Shop",
            visualType = ProductVisualType.GARLIC,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 65, mrp = 80),
                ProductWeightOption("500g", price = 125, mrp = 155),
                ProductWeightOption("1kg", price = 240, mrp = 295)
            )
        ),
        Product(
            id = "p_onion",
            name = "Red Onion (Peyaj)",
            brand = "Milon Fresh",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "500g",
            mrp = 70,
            price = 55,
            stockCount = 24,
            isFlashDeal = true,
            rating = 4.8,
            ratingCount = "2.1k",
            nutritionOrUsage = "40 kcal / 100g • Crisp, dry-skinned medium onions for curry & salad.",
            description = "Firm medium-sized red onions with zero moisture rot, delivered in 10 minutes.",
            shelfLife = "14 days",
            originInfo = "Milon Shop daily crate",
            visualType = ProductVisualType.ONION,
            badgeText = "UNDER ৳60",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 30, mrp = 38),
                ProductWeightOption("500g", price = 55, mrp = 70),
                ProductWeightOption("1kg", price = 98, mrp = 125)
            )
        ),
        Product(
            id = "p_eggs",
            name = "Farm Fresh Brown Eggs (Dim)",
            brand = "Milon Poultry",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.DAIRY_BREAD,
            packSize = "4 pcs",
            mrp = 60,
            price = 52,
            stockCount = 18,
            isFlashDeal = false,
            rating = 4.9,
            ratingCount = "3.0k",
            nutritionOrUsage = "6g Protein per egg • Double-checked clean shells packed in cushioned tray.",
            description = "Fresh farm eggs delivered safely in protective molded trays from Milon Shop.",
            shelfLife = "10 days",
            originInfo = "Chittmorom local farm",
            visualType = ProductVisualType.EGGS,
            badgeText = "FRESH",
            weightOptions = listOf(
                ProductWeightOption("4 pcs", price = 52, mrp = 60),
                ProductWeightOption("6 pcs", price = 76, mrp = 88),
                ProductWeightOption("12 pcs", price = 148, mrp = 175)
            )
        ),
        Product(
            id = "p_chili",
            name = "Green Chili & Coriander Bundle",
            brand = "Milon Fresh",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "250g",
            mrp = 30,
            price = 24,
            stockCount = 25,
            isFlashDeal = true,
            rating = 4.9,
            ratingCount = "1.7k",
            nutritionOrUsage = "Fresh spicy green chilies + fragrant dhonia leaves.",
            description = "Everyday kitchen garnish combo at a fixed express price.",
            shelfLife = "3 days",
            originInfo = "Picked fresh at dawn",
            visualType = ProductVisualType.CHILI,
            badgeText = "FIXED PRICE",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 24, mrp = 30),
                ProductWeightOption("500g", price = 45, mrp = 58),
                ProductWeightOption("1kg", price = 85, mrp = 110)
            )
        ),
        Product(
            id = "p_masala_chips",
            name = "Joynal Crispy Masala Chips",
            brand = "Joynal Snacks",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.MUNCHIES_BEVERAGES,
            packSize = "250g",
            mrp = 70,
            price = 55,
            stockCount = 30,
            isFlashDeal = true,
            rating = 4.7,
            ratingCount = "2.5k",
            nutritionOrUsage = "160 kcal / serving • Tangy chili-masala seasoned wafer chips.",
            description = "Crunchy golden potato chips dusted with Joynal Shop's popular spicy masala blend.",
            shelfLife = "4 months",
            originInfo = "Fresh crisp stock",
            visualType = ProductVisualType.KETTLE_CHIPS,
            badgeText = "৳55 PACK",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 55, mrp = 70),
                ProductWeightOption("500g", price = 98, mrp = 125),
                ProductWeightOption("1kg", price = 185, mrp = 235)
            )
        ),
        Product(
            id = "p_oil",
            name = "Pure Soybean Cooking Oil",
            brand = "Joynal Pantry",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.GROCERY_STAPLES,
            packSize = "250g",
            mrp = 55,
            price = 48,
            stockCount = 16,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "1.9k",
            nutritionOrUsage = "Vitamin A & E fortified • Light, odor-free cooking & frying oil.",
            description = "Sealed kitchen pouch for quick top-ups from Joynal Shop at fixed price.",
            shelfLife = "9 months",
            originInfo = "BSTI certified fortified oil",
            visualType = ProductVisualType.OIL,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 48, mrp = 55),
                ProductWeightOption("500g", price = 92, mrp = 108),
                ProductWeightOption("1kg", price = 178, mrp = 210)
            )
        ),
        Product(
            id = "p_masala",
            name = "Joynal Special Curry & Garam Masala",
            brand = "Joynal Spices",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.GROCERY_STAPLES,
            packSize = "250g",
            mrp = 105,
            price = 85,
            stockCount = 19,
            isFlashDeal = true,
            rating = 4.9,
            ratingCount = "2.2k",
            nutritionOrUsage = "Roasted cumin, coriander, cardamom, cinnamon & cloves • Zero artificial color.",
            description = "Freshly stone-ground aromatic curry & garam masala mix from Joynal Shop.",
            shelfLife = "12 months",
            originInfo = "Aroma-locked foil pouch",
            visualType = ProductVisualType.MASALA,
            badgeText = "BESTSELLER",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 85, mrp = 105),
                ProductWeightOption("500g", price = 160, mrp = 195),
                ProductWeightOption("1kg", price = 310, mrp = 380)
            )
        ),
        Product(
            id = "p_haldi_chili",
            name = "Pure Haldi & Red Chili Masala Combo",
            brand = "Joynal Spices",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.GROCERY_STAPLES,
            packSize = "250g",
            mrp = 95,
            price = 75,
            stockCount = 14,
            isFlashDeal = false,
            rating = 4.7,
            ratingCount = "840",
            nutritionOrUsage = "Pure turmeric & sun-dried red chili powder fresh mill pack.",
            description = "Everyday Bangladeshi kitchen spice combo at fixed weight prices.",
            shelfLife = "12 months",
            originInfo = "Joynal Shop spice shelf",
            visualType = ProductVisualType.MASALA,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 75, mrp = 95),
                ProductWeightOption("500g", price = 140, mrp = 175),
                ProductWeightOption("1kg", price = 265, mrp = 330)
            )
        ),
        Product(
            id = "p_chanachur_snack",
            name = "Spicy Jhal Chanachur & Peanut Mix",
            brand = "Joynal Snacks",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.MUNCHIES_BEVERAGES,
            packSize = "250g",
            mrp = 60,
            price = 48,
            stockCount = 22,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "1.5k",
            nutritionOrUsage = "Crunchy besan sev, roasted peanuts, curry leaves & tangy spice.",
            description = "Evening tea-time crunchy chanachur delivered in 11 minutes from Joynal Shop.",
            shelfLife = "5 months",
            originInfo = "Nitrogen sealed pack",
            visualType = ProductVisualType.COOKIES,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 48, mrp = 60),
                ProductWeightOption("500g", price = 90, mrp = 115),
                ProductWeightOption("1kg", price = 170, mrp = 210)
            )
        ),

        // Additional Fresh Produce & Essentials
        Product(
            id = "p_avocado",
            name = "Hass Avocados (Imported)",
            brand = "GreenHarvest",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "250g",
            mrp = 240,
            price = 169,
            stockCount = 7,
            isFlashDeal = true,
            rating = 4.8,
            ratingCount = "2.4k",
            nutritionOrUsage = "160 kcal / 100g • Rich in Omega-9 healthy fats, potassium & dietary fiber.",
            description = "Hand-selected creamy Hass avocados ripened for immediate toast, guacamole, and salads.",
            shelfLife = "3 days",
            originInfo = "Packed fresh at chilled 4°C bay",
            visualType = ProductVisualType.AVOCADO,
            badgeText = "FLASH DEAL",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 169, mrp = 240),
                ProductWeightOption("500g", price = 320, mrp = 440),
                ProductWeightOption("1kg", price = 599, mrp = 820)
            )
        ),
        Product(
            id = "p_spinach",
            name = "Triple-Washed Baby Spinach",
            brand = "LeafyCo",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "250g",
            mrp = 75,
            price = 55,
            stockCount = 4,
            isFlashDeal = false,
            rating = 4.6,
            ratingCount = "940",
            nutritionOrUsage = "23 kcal / 100g • Iron, Vitamin K & Folate rich. Ready-to-eat chilled pack.",
            description = "Tender crisp baby spinach leaves triple-washed in RO water and spun dry.",
            shelfLife = "2 days",
            originInfo = "Zero-pesticide polyhouse",
            visualType = ProductVisualType.SPINACH,
            badgeText = "ONLY 4 LEFT",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 55, mrp = 75),
                ProductWeightOption("500g", price = 98, mrp = 130),
                ProductWeightOption("1kg", price = 185, mrp = 240)
            )
        ),
        Product(
            id = "p_banana",
            name = "Sagar Kola / Robusta Bananas",
            brand = "Milon Fresh",
            shopId = "shop_milon",
            shopName = "Milon Shop",
            category = ProductCategory.FRESH_PRODUCE,
            packSize = "500g",
            mrp = 58,
            price = 42,
            stockCount = 18,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "6.1k",
            nutritionOrUsage = "89 kcal / 100g • Instant natural energy, potassium & prebiotic fiber.",
            description = "Naturally ripened sweet bananas with bright yellow peel.",
            shelfLife = "3 days",
            originInfo = "Kaptai orchard direct",
            visualType = ProductVisualType.BANANA,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 22, mrp = 30),
                ProductWeightOption("500g", price = 42, mrp = 58),
                ProductWeightOption("1kg", price = 78, mrp = 105)
            )
        ),

        // Dairy & Bread
        Product(
            id = "p_milk",
            name = "Farm Fresh A2 Cow Milk",
            brand = "VelvetDairy",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.DAIRY_BREAD,
            packSize = "500ml",
            mrp = 95,
            price = 84,
            stockCount = 15,
            isFlashDeal = false,
            rating = 4.9,
            ratingCount = "8.9k",
            nutritionOrUsage = "64 kcal / 100ml • 3.4g Protein, 3.8g Fat, 120mg Calcium. No preservatives.",
            description = "Pure A2 cow milk cold-chained to our Chittmorom chiller bay.",
            shelfLife = "3 days refrigerated",
            originInfo = "Chilled 4°C storage",
            visualType = ProductVisualType.MILK,
            badgeText = "BESTSELLER",
            weightOptions = listOf(
                ProductWeightOption("250ml", price = 45, mrp = 52),
                ProductWeightOption("500ml", price = 84, mrp = 95),
                ProductWeightOption("1L", price = 160, mrp = 185)
            )
        ),
        Product(
            id = "p_sourdough",
            name = "Artisan Country Sourdough Loaf",
            brand = "Crust & Crumb",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.DAIRY_BREAD,
            packSize = "500g",
            mrp = 150,
            price = 95,
            stockCount = 3,
            isFlashDeal = true,
            rating = 4.8,
            ratingCount = "1.5k",
            nutritionOrUsage = "245 kcal / 100g • 24-hour wild-fermented starter.",
            description = "Blistered golden crust with airy chewy crumb; baked at 5 AM daily.",
            shelfLife = "3 days",
            originInfo = "Small-batch bakery",
            visualType = ProductVisualType.BREAD,
            badgeText = "FLASH DEAL",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 52, mrp = 75),
                ProductWeightOption("500g", price = 95, mrp = 150),
                ProductWeightOption("1kg", price = 180, mrp = 270)
            )
        ),
        Product(
            id = "p_yogurt",
            name = "High-Protein Greek Yogurt (Plain)",
            brand = "PureCult",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.DAIRY_BREAD,
            packSize = "500g",
            mrp = 190,
            price = 155,
            stockCount = 9,
            isFlashDeal = false,
            rating = 4.7,
            ratingCount = "2.2k",
            nutritionOrUsage = "10g Protein / 100g • Live active probiotic cultures.",
            description = "Strained velvety Greek yogurt packed with protein.",
            shelfLife = "10 days chilled",
            originInfo = "Chilled 2°C storage",
            visualType = ProductVisualType.GREEK_YOGURT,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 85, mrp = 105),
                ProductWeightOption("500g", price = 155, mrp = 190),
                ProductWeightOption("1kg", price = 295, mrp = 360)
            )
        ),
        Product(
            id = "p_butter",
            name = "Cultured Salted Table Butter",
            brand = "VelvetDairy",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.DAIRY_BREAD,
            packSize = "250g",
            mrp = 235,
            price = 195,
            stockCount = 11,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "5.3k",
            nutritionOrUsage = "720 kcal / 100g • 82% pure milkfat churned from sweet cream.",
            description = "Rich golden spreadable butter with delicate sea-salt crystals.",
            shelfLife = "6 months refrigerated",
            originInfo = "Slow-churned creamery",
            visualType = ProductVisualType.BUTTER,
            weightOptions = listOf(
                ProductWeightOption("250g", price = 195, mrp = 235),
                ProductWeightOption("500g", price = 375, mrp = 450),
                ProductWeightOption("1kg", price = 720, mrp = 860)
            )
        ),

        // Munchies & Beverages
        Product(
            id = "p_chips",
            name = "Sea Salt & Cracked Pepper Kettle Chips",
            brand = "CrunchCraft",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.MUNCHIES_BEVERAGES,
            packSize = "250g",
            mrp = 130,
            price = 95,
            stockCount = 14,
            isFlashDeal = true,
            rating = 4.7,
            ratingCount = "3.7k",
            nutritionOrUsage = "495 kcal / 100g • Small-batch cooked in cold-pressed sunflower oil.",
            description = "Extra-thick ridge-cut potato chips seasoned with flaky coastal sea salt.",
            shelfLife = "4 months",
            originInfo = "Nitrogen-flushed crispness",
            visualType = ProductVisualType.KETTLE_CHIPS,
            badgeText = "27% OFF",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 95, mrp = 130),
                ProductWeightOption("500g", price = 180, mrp = 245),
                ProductWeightOption("1kg", price = 340, mrp = 460)
            )
        ),
        Product(
            id = "p_soda",
            name = "Sparkling Yuzu & Mint Tonic",
            brand = "FizzLab",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.MUNCHIES_BEVERAGES,
            packSize = "330 ml can",
            mrp = 80,
            price = 60,
            stockCount = 12,
            isFlashDeal = true,
            rating = 4.6,
            ratingCount = "1.1k",
            nutritionOrUsage = "18 kcal / 100ml • Real citrus extract, served ice-cold.",
            description = "Delivered ice-cold straight from beverage chillers for instant refreshment.",
            shelfLife = "9 months",
            originInfo = "Served chilled at 4°C",
            visualType = ProductVisualType.SPARKLING_SODA,
            badgeText = "CHILLED"
        ),
        Product(
            id = "p_coldbrew",
            name = "Single-Origin Nitro Cold Brew",
            brand = "RoastVolt",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.MUNCHIES_BEVERAGES,
            packSize = "250 ml bottle",
            mrp = 140,
            price = 99,
            stockCount = 6,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "2.9k",
            nutritionOrUsage = "5 kcal / bottle • 100% Arabica beans, 18-hour cold steep.",
            description = "Silky zero-sugar cold brew coffee with dark chocolate tasting notes.",
            shelfLife = "30 days chilled",
            originInfo = "Estate-grown Arabica",
            visualType = ProductVisualType.COLD_BREW
        ),

        // Instant Food
        Product(
            id = "p_ramen",
            name = "Korean Spicy Kimchi Ramen Bowl",
            brand = "SeoulBowl",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.INSTANT_FOOD,
            packSize = "250g",
            mrp = 140,
            price = 99,
            stockCount = 16,
            isFlashDeal = true,
            rating = 4.7,
            ratingCount = "4.4k",
            nutritionOrUsage = "390 kcal / bowl • Ready in 4 minutes with boiling water.",
            description = "Chewy wheat noodles in umami-packed kimchi broth.",
            shelfLife = "8 months",
            originInfo = "Authentic spice paste",
            visualType = ProductVisualType.RAMEN,
            badgeText = "FLASH DEAL",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 99, mrp = 140),
                ProductWeightOption("500g", price = 185, mrp = 250),
                ProductWeightOption("1kg", price = 350, mrp = 470)
            )
        ),
        Product(
            id = "p_dumplings",
            name = "Crispy Veg Gyoza Dumplings + Dip",
            brand = "SeoulBowl",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.INSTANT_FOOD,
            packSize = "250g",
            mrp = 220,
            price = 175,
            stockCount = 2,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "1.3k",
            nutritionOrUsage = "190 kcal / 4 pcs • Pan-sear or air-fry in 6 mins from frozen.",
            description = "Delicate pleated wrappers stuffed with shiitake, cabbage, and ginger.",
            shelfLife = "6 months frozen",
            originInfo = "Kept at -18°C freezer bay",
            visualType = ProductVisualType.DUMPLINGS,
            badgeText = "LOW STOCK",
            weightOptions = listOf(
                ProductWeightOption("250g", price = 175, mrp = 220),
                ProductWeightOption("500g", price = 330, mrp = 410),
                ProductWeightOption("1kg", price = 620, mrp = 780)
            )
        ),

        // Personal Care & Household
        Product(
            id = "p_sunscreen",
            name = "Invisible Dewy Sunscreen SPF 50+",
            brand = "SunShield",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.PERSONAL_CARE,
            packSize = "50 g tube",
            mrp = 449,
            price = 349,
            stockCount = 6,
            isFlashDeal = true,
            rating = 4.9,
            ratingCount = "3.4k",
            nutritionOrUsage = "SPF 50+ PA++++ • Hyaluronic acid & ceramides. Zero white cast.",
            description = "Ultra-light gel-cream UV shield that absorbs in 10 seconds.",
            shelfLife = "24 months",
            originInfo = "Broad-spectrum UVA/UVB",
            visualType = ProductVisualType.SUNSCREEN,
            badgeText = "TOP RATED"
        ),
        Product(
            id = "p_detergent",
            name = "Bio-Enzyme Liquid Laundry Detergent",
            brand = "SparkHome",
            shopId = "shop_hub",
            shopName = "Chittmorom Hub",
            category = ProductCategory.HOUSEHOLD,
            packSize = "1 L bottle",
            mrp = 280,
            price = 219,
            stockCount = 9,
            isFlashDeal = false,
            rating = 4.8,
            ratingCount = "3.1k",
            nutritionOrUsage = "Front & Top Load • Plant-derived stain enzymes.",
            description = "Concentrated low-foam formula tough on collar stains.",
            shelfLife = "24 months",
            originInfo = "Biodegradable surfactants",
            visualType = ProductVisualType.DETERGENT
        ),
        Product(
            id = "p_dishgel",
            name = "Lemon & Aloe Grease-Cut Dish Gel",
            brand = "SparkHome",
            shopId = "shop_joynal",
            shopName = "Joynal Shop",
            category = ProductCategory.HOUSEHOLD,
            packSize = "500 ml pouch",
            mrp = 115,
            price = 89,
            stockCount = 13,
            isFlashDeal = false,
            rating = 4.7,
            ratingCount = "2.5k",
            nutritionOrUsage = "1 drop cleans a full sink • pH-balanced aloe protects hands.",
            description = "Cuts stubborn cooking oil residue cleanly.",
            shelfLife = "24 months",
            originInfo = "Zero harsh phosphates",
            visualType = ProductVisualType.DISH_GEL
        )
    )

    val initialAddresses: List<DeliveryAddress> = listOf(
        DeliveryAddress(
            id = "addr_home",
            label = "Home",
            recipientName = "Thui May Marma",
            phone = "+880 1712-345678",
            flatAndBuilding = "Chittmorom Boro Para",
            streetAndLandmark = "Chittmorom, Kaptai, Rangamati",
            pinCode = "4530",
            isDefault = true
        ),
        DeliveryAddress(
            id = "addr_work",
            label = "Work",
            recipientName = "Thui May Marma",
            phone = "+880 1712-345678",
            flatAndBuilding = "House 14, Road 71",
            streetAndLandmark = "Gulshan-2 Circle, Dhaka",
            pinCode = "1212",
            isDefault = false
        )
    )

    fun buildInitialOrderHistory(products: List<Product>): List<OrderRecord> {
        val tomato = products.first { it.id == "p_tomato_deshi" }
        val onion = products.first { it.id == "p_onion" }
        val eggs = products.first { it.id == "p_eggs" }
        val oil = products.first { it.id == "p_oil" }
        val masala = products.first { it.id == "p_masala" }
        val chips = products.first { it.id == "p_masala_chips" }

        val homeAddr = initialAddresses.first()

        return listOf(
            OrderRecord(
                orderId = "ZAP-85012",
                placedAtLabel = "3 mins ago",
                etaMinutes = 6,
                status = OrderStatus.OUT_FOR_DELIVERY,
                items = listOf(
                    CartItem(tomato, 2),
                    CartItem(onion, 1),
                    CartItem(eggs, 1),
                    CartItem(masala, 1)
                ),
                itemSubtotal = 262,
                handlingFee = 5,
                deliveryFee = 0,
                discountAmount = 0,
                taxes = 13,
                grandTotal = 280,
                address = homeAddr,
                paymentMethod = PaymentMethod.BKASH,
                darkStoreName = "Milon Shop • Chittmorom Boro Para",
                riderName = "Mong Ba Ching Marma",
                paymentWalletNumber = "017••••5678",
                riderProgress = 0.72f,
                riderSecondsLeft = 360,
                riderLocationText = "Crossing Chittmorom Bazar Rd • 0.35 km away"
            ),
            OrderRecord(
                orderId = "ZAP-84920",
                placedAtLabel = "Yesterday, 6:42 PM",
                etaMinutes = 10,
                status = OrderStatus.DELIVERED,
                items = listOf(
                    CartItem(oil, 1),
                    CartItem(masala, 1),
                    CartItem(chips, 2)
                ),
                itemSubtotal = 243,
                handlingFee = 5,
                deliveryFee = 0,
                discountAmount = 0,
                taxes = 12,
                grandTotal = 260,
                address = homeAddr,
                paymentMethod = PaymentMethod.COD,
                darkStoreName = "Joynal Shop • Chittmorom Bazar",
                riderName = "Mong Ba Ching Marma",
                codChangePreference = "Exact cash ready",
                riderProgress = 1f,
                riderSecondsLeft = 0,
                riderLocationText = "Delivered to Thui May Marma • Chittmorom Boro Para"
            )
        )
    }

    fun buildWhatsAppContacts(
        customerName: String,
        customerPhone: String,
        activeRiderName: String?,
        activeOrderId: String?
    ): List<WhatsAppContact> = listOf(
        WhatsAppContact(
            id = "wa_customer",
            name = customerName,
            role = "Customer • Chittmorom Boro Para",
            phone = customerPhone,
            defaultMessage = "Hi $customerName, your ZapCart order ${activeOrderId ?: ""} is arriving on time at Chittmorom Boro Para.",
            isCustomer = true
        ),
        WhatsAppContact(
            id = "wa_rider",
            name = activeRiderName ?: "Mong Ba Ching Marma",
            role = "Live Delivery Rider",
            phone = "+880 1911-778899",
            defaultMessage = "Hi ${activeRiderName ?: "Mong Ba Ching Marma"}, calling regarding ZapCart order ${activeOrderId ?: ""} at Chittmorom Boro Para."
        ),
        WhatsAppContact(
            id = "wa_shop_milon",
            name = "Milon Shop",
            role = "Tomato, Garlic, Onion, Eggs",
            phone = "+880 1711-223344",
            defaultMessage = "Hello Milon Shop, calling from ZapCart customer $customerName (Chittmorom Boro Para)."
        ),
        WhatsAppContact(
            id = "wa_shop_joynal",
            name = "Joynal Shop",
            role = "Chips, Oil, Masala & Staples",
            phone = "+880 1811-445566",
            defaultMessage = "Hello Joynal Shop, calling from ZapCart customer $customerName (Chittmorom Boro Para)."
        ),
        WhatsAppContact(
            id = "wa_support",
            name = "ZapCart Customer Care",
            role = "24/7 Order & Delivery Desk",
            phone = "+880 1700-112233",
            defaultMessage = "Hi ZapCart Support, customer $customerName needs help with Chittmorom Boro Para delivery."
        )
    )

    val initialWhatsAppCallLogs: List<WhatsAppCallLog> = listOf(
        WhatsAppCallLog(
            id = "log_1",
            contactName = "Mong Ba Ching Marma (Rider)",
            phone = "+880 1911-778899",
            callMode = "WhatsApp Call",
            timestampLabel = "2 mins ago",
            statusNote = "Confirmed gate entry at Chittmorom Boro Para"
        ),
        WhatsAppCallLog(
            id = "log_2",
            contactName = "Milon Shop",
            phone = "+880 1711-223344",
            callMode = "WhatsApp Chat",
            timestampLabel = "15 mins ago",
            statusNote = "Fresh tomato & onion pack verified"
        )
    )
}
