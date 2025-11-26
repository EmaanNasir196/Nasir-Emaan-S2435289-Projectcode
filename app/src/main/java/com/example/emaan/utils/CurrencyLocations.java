package com.example.emaan.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to map currency codes to capital city coordinates
 * Source: Wikipedia and official geographic data
 * Coordinates represent capital cities or financial centers
 */
public class CurrencyLocations {
    
    public static class Location {
        public final double latitude;
        public final double longitude;
        public final String cityName;
        
        public Location(double latitude, double longitude, String cityName) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.cityName = cityName;
        }
    }
    
    private static final Map<String, Location> currencyLocations = new HashMap<>();
    
    static {
        // Major currencies
        currencyLocations.put("USD", new Location(38.8951, -77.0364, "Washington D.C., USA"));
        currencyLocations.put("EUR", new Location(50.8503, 4.3517, "Brussels, Belgium (EU)"));
        currencyLocations.put("JPY", new Location(35.6762, 139.6503, "Tokyo, Japan"));
        currencyLocations.put("GBP", new Location(51.5074, -0.1278, "London, UK"));
        currencyLocations.put("CHF", new Location(46.9480, 7.4474, "Bern, Switzerland"));
        currencyLocations.put("CAD", new Location(45.4215, -75.6972, "Ottawa, Canada"));
        currencyLocations.put("AUD", new Location(-35.2809, 149.1300, "Canberra, Australia"));
        currencyLocations.put("NZD", new Location(-41.2865, 174.7762, "Wellington, New Zealand"));
        
        // Asian currencies
        currencyLocations.put("CNY", new Location(39.9042, 116.4074, "Beijing, China"));
        currencyLocations.put("HKD", new Location(22.3193, 114.1694, "Hong Kong"));
        currencyLocations.put("SGD", new Location(1.3521, 103.8198, "Singapore"));
        currencyLocations.put("INR", new Location(28.6139, 77.2090, "New Delhi, India"));
        currencyLocations.put("KRW", new Location(37.5665, 126.9780, "Seoul, South Korea"));
        currencyLocations.put("THB", new Location(13.7563, 100.5018, "Bangkok, Thailand"));
        currencyLocations.put("MYR", new Location(3.1390, 101.6869, "Kuala Lumpur, Malaysia"));
        currencyLocations.put("IDR", new Location(-6.2088, 106.8456, "Jakarta, Indonesia"));
        currencyLocations.put("PHP", new Location(14.5995, 120.9842, "Manila, Philippines"));
        currencyLocations.put("VND", new Location(21.0285, 105.8542, "Hanoi, Vietnam"));
        currencyLocations.put("PKR", new Location(33.6844, 73.0479, "Islamabad, Pakistan"));
        currencyLocations.put("BDT", new Location(23.8103, 90.4125, "Dhaka, Bangladesh"));
        currencyLocations.put("LKR", new Location(6.9271, 79.8612, "Colombo, Sri Lanka"));
        currencyLocations.put("NPR", new Location(27.7172, 85.3240, "Kathmandu, Nepal"));
        currencyLocations.put("MMK", new Location(16.8661, 96.1951, "Naypyidaw, Myanmar"));
        currencyLocations.put("KHR", new Location(11.5564, 104.9282, "Phnom Penh, Cambodia"));
        currencyLocations.put("LAK", new Location(17.9757, 102.6331, "Vientiane, Laos"));
        currencyLocations.put("TWD", new Location(25.0330, 121.5654, "Taipei, Taiwan"));
        
        // Middle Eastern currencies
        currencyLocations.put("AED", new Location(24.4539, 54.3773, "Abu Dhabi, UAE"));
        currencyLocations.put("SAR", new Location(24.7136, 46.6753, "Riyadh, Saudi Arabia"));
        currencyLocations.put("QAR", new Location(25.2854, 51.5310, "Doha, Qatar"));
        currencyLocations.put("KWD", new Location(29.3759, 47.9774, "Kuwait City, Kuwait"));
        currencyLocations.put("BHD", new Location(26.0667, 50.5577, "Manama, Bahrain"));
        currencyLocations.put("OMR", new Location(23.5880, 58.3829, "Muscat, Oman"));
        currencyLocations.put("JOD", new Location(31.9454, 35.9284, "Amman, Jordan"));
        currencyLocations.put("ILS", new Location(31.7683, 35.2137, "Jerusalem, Israel"));
        currencyLocations.put("TRY", new Location(39.9334, 32.8597, "Ankara, Turkey"));
        currencyLocations.put("IQD", new Location(33.3152, 44.3661, "Baghdad, Iraq"));
        currencyLocations.put("IRR", new Location(35.6892, 51.3890, "Tehran, Iran"));
        currencyLocations.put("LBP", new Location(33.8886, 35.4955, "Beirut, Lebanon"));
        currencyLocations.put("SYP", new Location(33.5138, 36.2765, "Damascus, Syria"));
        
        // European currencies
        currencyLocations.put("NOK", new Location(59.9139, 10.7522, "Oslo, Norway"));
        currencyLocations.put("SEK", new Location(59.3293, 18.0686, "Stockholm, Sweden"));
        currencyLocations.put("DKK", new Location(55.6761, 12.5683, "Copenhagen, Denmark"));
        currencyLocations.put("ISK", new Location(64.1466, -21.9426, "Reykjavik, Iceland"));
        currencyLocations.put("CZK", new Location(50.0755, 14.4378, "Prague, Czech Republic"));
        currencyLocations.put("PLN", new Location(52.2297, 21.0122, "Warsaw, Poland"));
        currencyLocations.put("HUF", new Location(47.4979, 19.0402, "Budapest, Hungary"));
        currencyLocations.put("RON", new Location(44.4268, 26.1025, "Bucharest, Romania"));
        currencyLocations.put("BGN", new Location(42.6977, 23.3219, "Sofia, Bulgaria"));
        currencyLocations.put("HRK", new Location(45.8150, 15.9819, "Zagreb, Croatia"));
        currencyLocations.put("RSD", new Location(44.7866, 20.4489, "Belgrade, Serbia"));
        currencyLocations.put("RUB", new Location(55.7558, 37.6173, "Moscow, Russia"));
        currencyLocations.put("UAH", new Location(50.4501, 30.5234, "Kyiv, Ukraine"));
        currencyLocations.put("BYN", new Location(53.9045, 27.5615, "Minsk, Belarus"));
        currencyLocations.put("MDL", new Location(47.0105, 28.8638, "Chisinau, Moldova"));
        currencyLocations.put("GEL", new Location(41.7151, 44.8271, "Tbilisi, Georgia"));
        currencyLocations.put("AMD", new Location(40.1792, 44.4991, "Yerevan, Armenia"));
        currencyLocations.put("AZN", new Location(40.4093, 49.8671, "Baku, Azerbaijan"));
        currencyLocations.put("KGS", new Location(42.8746, 74.5698, "Bishkek, Kyrgyzstan"));
        currencyLocations.put("KZT", new Location(51.1694, 71.4491, "Astana, Kazakhstan"));
        currencyLocations.put("UZS", new Location(41.2995, 69.2401, "Tashkent, Uzbekistan"));
        currencyLocations.put("TJS", new Location(38.5598, 68.7738, "Dushanbe, Tajikistan"));
        currencyLocations.put("TMT", new Location(37.9601, 58.3261, "Ashgabat, Turkmenistan"));
        
        // African currencies
        currencyLocations.put("ZAR", new Location(-25.7479, 28.2293, "Pretoria, South Africa"));
        currencyLocations.put("EGP", new Location(30.0444, 31.2357, "Cairo, Egypt"));
        currencyLocations.put("NGN", new Location(9.0765, 7.3986, "Abuja, Nigeria"));
        currencyLocations.put("KES", new Location(-1.2864, 36.8172, "Nairobi, Kenya"));
        currencyLocations.put("TZS", new Location(-6.7924, 39.2083, "Dodoma, Tanzania"));
        currencyLocations.put("UGX", new Location(0.3476, 32.5825, "Kampala, Uganda"));
        currencyLocations.put("GHS", new Location(5.6037, -0.1870, "Accra, Ghana"));
        currencyLocations.put("MAD", new Location(34.0209, -6.8416, "Rabat, Morocco"));
        currencyLocations.put("DZD", new Location(36.7538, 3.0588, "Algiers, Algeria"));
        currencyLocations.put("TND", new Location(36.8065, 10.1815, "Tunis, Tunisia"));
        currencyLocations.put("LYD", new Location(32.8872, 13.1913, "Tripoli, Libya"));
        currencyLocations.put("SDG", new Location(15.5007, 32.5599, "Khartoum, Sudan"));
        currencyLocations.put("ETB", new Location(9.0320, 38.7469, "Addis Ababa, Ethiopia"));
        currencyLocations.put("AOA", new Location(-8.8390, 13.2894, "Luanda, Angola"));
        currencyLocations.put("MZN", new Location(-25.9655, 32.5832, "Maputo, Mozambique"));
        currencyLocations.put("ZMW", new Location(-15.3875, 28.3228, "Lusaka, Zambia"));
        currencyLocations.put("BWP", new Location(-24.6282, 25.9231, "Gaborone, Botswana"));
        currencyLocations.put("NAD", new Location(-22.5609, 17.0658, "Windhoek, Namibia"));
        currencyLocations.put("MUR", new Location(-20.1609, 57.5012, "Port Louis, Mauritius"));
        currencyLocations.put("SCR", new Location(-4.6191, 55.4513, "Victoria, Seychelles"));
        currencyLocations.put("RWF", new Location(-1.9403, 29.8739, "Kigali, Rwanda"));
        
        // American currencies
        currencyLocations.put("MXN", new Location(19.4326, -99.1332, "Mexico City, Mexico"));
        currencyLocations.put("BRL", new Location(-15.8267, -47.9218, "Brasília, Brazil"));
        currencyLocations.put("ARS", new Location(-34.6037, -58.3816, "Buenos Aires, Argentina"));
        currencyLocations.put("CLP", new Location(-33.4489, -70.6693, "Santiago, Chile"));
        currencyLocations.put("COP", new Location(4.7110, -74.0721, "Bogotá, Colombia"));
        currencyLocations.put("PEN", new Location(-12.0464, -77.0428, "Lima, Peru"));
        currencyLocations.put("VEF", new Location(10.4806, -66.9036, "Caracas, Venezuela"));
        currencyLocations.put("UYU", new Location(-34.9011, -56.1645, "Montevideo, Uruguay"));
        currencyLocations.put("PYG", new Location(-25.2637, -57.5759, "Asunción, Paraguay"));
        currencyLocations.put("BOB", new Location(-16.5000, -68.1500, "La Paz, Bolivia"));
        currencyLocations.put("CRC", new Location(9.9281, -84.0907, "San José, Costa Rica"));
        currencyLocations.put("GTQ", new Location(14.6349, -90.5069, "Guatemala City, Guatemala"));
        currencyLocations.put("HNL", new Location(14.0723, -87.1921, "Tegucigalpa, Honduras"));
        currencyLocations.put("NIO", new Location(12.1150, -86.2362, "Managua, Nicaragua"));
        currencyLocations.put("DOP", new Location(18.4861, -69.9312, "Santo Domingo, Dominican Republic"));
        currencyLocations.put("JMD", new Location(18.0179, -76.8099, "Kingston, Jamaica"));
        currencyLocations.put("TTD", new Location(10.6918, -61.2225, "Port of Spain, Trinidad"));
        currencyLocations.put("CUP", new Location(23.1136, -82.3666, "Havana, Cuba"));
        currencyLocations.put("PAB", new Location(9.1021, -79.4028, "Panama City, Panama"));
        
        // Oceania currencies
        currencyLocations.put("FJD", new Location(-18.1248, 178.4501, "Suva, Fiji"));
        currencyLocations.put("PGK", new Location(-9.4438, 147.1803, "Port Moresby, PNG"));
        currencyLocations.put("SBD", new Location(-9.4280, 159.9498, "Honiara, Solomon Islands"));
        currencyLocations.put("VUV", new Location(-17.7334, 168.3273, "Port Vila, Vanuatu"));
        currencyLocations.put("WST", new Location(-13.8506, -171.7513, "Apia, Samoa"));
        currencyLocations.put("TOP", new Location(-21.1393, -175.2019, "Nuku'alofa, Tonga"));
    }
    
    /**
     * Get location for a currency code
     */
    public static Location getLocationForCurrency(String currencyCode) {
        return currencyLocations.get(currencyCode);
    }
    
    /**
     * Check if location exists for currency
     */
    public static boolean hasLocationForCurrency(String currencyCode) {
        return currencyLocations.containsKey(currencyCode);
    }
}

