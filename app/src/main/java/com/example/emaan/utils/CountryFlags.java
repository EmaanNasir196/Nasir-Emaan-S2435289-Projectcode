package com.example.emaan.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to map currency codes to country flag images
 * Primary source: Flagpedia.net (reliable, high-quality PNG flags)
 * Fallback source: flagcdn.com
 * Reference: https://flagpedia.net/
 */
public class CountryFlags {
    
    // Primary URL for flag images - Flagpedia.net (more reliable)
    // Using "normal" size (256px) for sharp, high-quality rendering
    private static final String FLAG_BASE_URL_PRIMARY = "https://flagpedia.net/data/flags/normal/";
    
    // Fallback URL - flagcdn.com
    private static final String FLAG_BASE_URL_FALLBACK = "https://flagcdn.com/w80/";
    
    private static final String FLAG_FORMAT = ".png";
    
    // Map currency codes to ISO 3166-1 alpha-2 country codes
    private static final Map<String, String> currencyToCountryCode = new HashMap<>();
    
    static {
        // Major currencies
        currencyToCountryCode.put("USD", "us"); // United States
        currencyToCountryCode.put("EUR", "eu"); // European Union
        currencyToCountryCode.put("JPY", "jp"); // Japan
        currencyToCountryCode.put("GBP", "gb"); // United Kingdom
        currencyToCountryCode.put("CHF", "ch"); // Switzerland
        currencyToCountryCode.put("CAD", "ca"); // Canada
        currencyToCountryCode.put("AUD", "au"); // Australia
        currencyToCountryCode.put("NZD", "nz"); // New Zealand
        
        // Asian currencies
        currencyToCountryCode.put("CNY", "cn"); // China
        currencyToCountryCode.put("HKD", "hk"); // Hong Kong
        currencyToCountryCode.put("SGD", "sg"); // Singapore
        currencyToCountryCode.put("INR", "in"); // India
        currencyToCountryCode.put("KRW", "kr"); // South Korea
        currencyToCountryCode.put("THB", "th"); // Thailand
        currencyToCountryCode.put("MYR", "my"); // Malaysia
        currencyToCountryCode.put("IDR", "id"); // Indonesia
        currencyToCountryCode.put("PHP", "ph"); // Philippines
        currencyToCountryCode.put("VND", "vn"); // Vietnam
        currencyToCountryCode.put("PKR", "pk"); // Pakistan
        currencyToCountryCode.put("BDT", "bd"); // Bangladesh
        currencyToCountryCode.put("LKR", "lk"); // Sri Lanka
        currencyToCountryCode.put("NPR", "np"); // Nepal
        currencyToCountryCode.put("MMK", "mm"); // Myanmar
        currencyToCountryCode.put("KHR", "kh"); // Cambodia
        currencyToCountryCode.put("LAK", "la"); // Laos
        currencyToCountryCode.put("TWD", "tw"); // Taiwan
        
        // Middle Eastern currencies
        currencyToCountryCode.put("AED", "ae"); // UAE
        currencyToCountryCode.put("SAR", "sa"); // Saudi Arabia
        currencyToCountryCode.put("QAR", "qa"); // Qatar
        currencyToCountryCode.put("KWD", "kw"); // Kuwait
        currencyToCountryCode.put("BHD", "bh"); // Bahrain
        currencyToCountryCode.put("OMR", "om"); // Oman
        currencyToCountryCode.put("JOD", "jo"); // Jordan
        currencyToCountryCode.put("ILS", "il"); // Israel
        currencyToCountryCode.put("TRY", "tr"); // Turkey
        currencyToCountryCode.put("IQD", "iq"); // Iraq
        currencyToCountryCode.put("IRR", "ir"); // Iran
        currencyToCountryCode.put("LBP", "lb"); // Lebanon
        currencyToCountryCode.put("SYP", "sy"); // Syria
        
        // European currencies
        currencyToCountryCode.put("NOK", "no"); // Norway
        currencyToCountryCode.put("SEK", "se"); // Sweden
        currencyToCountryCode.put("DKK", "dk"); // Denmark
        currencyToCountryCode.put("ISK", "is"); // Iceland
        currencyToCountryCode.put("CZK", "cz"); // Czech Republic
        currencyToCountryCode.put("PLN", "pl"); // Poland
        currencyToCountryCode.put("HUF", "hu"); // Hungary
        currencyToCountryCode.put("RON", "ro"); // Romania
        currencyToCountryCode.put("BGN", "bg"); // Bulgaria
        currencyToCountryCode.put("HRK", "hr"); // Croatia
        currencyToCountryCode.put("RSD", "rs"); // Serbia
        currencyToCountryCode.put("RUB", "ru"); // Russia
        currencyToCountryCode.put("UAH", "ua"); // Ukraine
        currencyToCountryCode.put("BYN", "by"); // Belarus
        currencyToCountryCode.put("MDL", "md"); // Moldova
        currencyToCountryCode.put("GEL", "ge"); // Georgia
        currencyToCountryCode.put("AMD", "am"); // Armenia
        currencyToCountryCode.put("AZN", "az"); // Azerbaijan
        currencyToCountryCode.put("KGS", "kg"); // Kyrgyzstan
        currencyToCountryCode.put("KZT", "kz"); // Kazakhstan
        currencyToCountryCode.put("UZS", "uz"); // Uzbekistan
        currencyToCountryCode.put("TJS", "tj"); // Tajikistan
        currencyToCountryCode.put("TMT", "tm"); // Turkmenistan
        
        // African currencies
        currencyToCountryCode.put("ZAR", "za"); // South Africa
        currencyToCountryCode.put("EGP", "eg"); // Egypt
        currencyToCountryCode.put("NGN", "ng"); // Nigeria
        currencyToCountryCode.put("KES", "ke"); // Kenya
        currencyToCountryCode.put("TZS", "tz"); // Tanzania
        currencyToCountryCode.put("UGX", "ug"); // Uganda
        currencyToCountryCode.put("GHS", "gh"); // Ghana
        currencyToCountryCode.put("MAD", "ma"); // Morocco
        currencyToCountryCode.put("DZD", "dz"); // Algeria
        currencyToCountryCode.put("TND", "tn"); // Tunisia
        currencyToCountryCode.put("LYD", "ly"); // Libya
        currencyToCountryCode.put("SDG", "sd"); // Sudan
        currencyToCountryCode.put("ETB", "et"); // Ethiopia
        currencyToCountryCode.put("XOF", "sn"); // West African CFA (Senegal flag)
        currencyToCountryCode.put("XAF", "cm"); // Central African CFA (Cameroon flag)
        currencyToCountryCode.put("AOA", "ao"); // Angola
        currencyToCountryCode.put("MZN", "mz"); // Mozambique
        currencyToCountryCode.put("ZMW", "zm"); // Zambia
        currencyToCountryCode.put("BWP", "bw"); // Botswana
        currencyToCountryCode.put("NAD", "na"); // Namibia
        currencyToCountryCode.put("MUR", "mu"); // Mauritius
        currencyToCountryCode.put("SCR", "sc"); // Seychelles
        currencyToCountryCode.put("RWF", "rw"); // Rwanda
        currencyToCountryCode.put("GMD", "gm"); // Gambia
        currencyToCountryCode.put("SLL", "sl"); // Sierra Leone
        currencyToCountryCode.put("GNF", "gn"); // Guinea
        
        // American currencies
        currencyToCountryCode.put("MXN", "mx"); // Mexico
        currencyToCountryCode.put("BRL", "br"); // Brazil
        currencyToCountryCode.put("ARS", "ar"); // Argentina
        currencyToCountryCode.put("CLP", "cl"); // Chile
        currencyToCountryCode.put("COP", "co"); // Colombia
        currencyToCountryCode.put("PEN", "pe"); // Peru
        currencyToCountryCode.put("VEF", "ve"); // Venezuela
        currencyToCountryCode.put("UYU", "uy"); // Uruguay
        currencyToCountryCode.put("PYG", "py"); // Paraguay
        currencyToCountryCode.put("BOB", "bo"); // Bolivia
        currencyToCountryCode.put("CRC", "cr"); // Costa Rica
        currencyToCountryCode.put("GTQ", "gt"); // Guatemala
        currencyToCountryCode.put("HNL", "hn"); // Honduras
        currencyToCountryCode.put("NIO", "ni"); // Nicaragua
        currencyToCountryCode.put("DOP", "do"); // Dominican Republic
        currencyToCountryCode.put("JMD", "jm"); // Jamaica
        currencyToCountryCode.put("TTD", "tt"); // Trinidad and Tobago
        currencyToCountryCode.put("BSD", "bs"); // Bahamas
        currencyToCountryCode.put("BBD", "bb"); // Barbados
        currencyToCountryCode.put("XCD", "ag"); // East Caribbean (Antigua flag)
        currencyToCountryCode.put("HTG", "ht"); // Haiti
        currencyToCountryCode.put("CUP", "cu"); // Cuba
        currencyToCountryCode.put("PAB", "pa"); // Panama
        currencyToCountryCode.put("SVC", "sv"); // El Salvador
        currencyToCountryCode.put("BZD", "bz"); // Belize
        currencyToCountryCode.put("GYD", "gy"); // Guyana
        currencyToCountryCode.put("SRD", "sr"); // Suriname
        currencyToCountryCode.put("AWG", "aw"); // Aruba
        currencyToCountryCode.put("ANG", "cw"); // Netherlands Antilles (Curaçao flag)
        
        // Oceania currencies
        currencyToCountryCode.put("FJD", "fj"); // Fiji
        currencyToCountryCode.put("PGK", "pg"); // Papua New Guinea
        currencyToCountryCode.put("SBD", "sb"); // Solomon Islands
        currencyToCountryCode.put("VUV", "vu"); // Vanuatu
        currencyToCountryCode.put("WST", "ws"); // Samoa
        currencyToCountryCode.put("TOP", "to"); // Tonga
        currencyToCountryCode.put("XPF", "pf"); // Pacific Franc (French Polynesia)
        
        // Other
        currencyToCountryCode.put("AFN", "af"); // Afghanistan
        currencyToCountryCode.put("ALL", "al"); // Albania
        currencyToCountryCode.put("BAM", "ba"); // Bosnia
        currencyToCountryCode.put("BND", "bn"); // Brunei
        currencyToCountryCode.put("BTN", "bt"); // Bhutan
        currencyToCountryCode.put("BIF", "bi"); // Burundi
        currencyToCountryCode.put("CVE", "cv"); // Cape Verde
        currencyToCountryCode.put("CDF", "cd"); // Congo
        currencyToCountryCode.put("DJF", "dj"); // Djibouti
        currencyToCountryCode.put("ERN", "er"); // Eritrea
        currencyToCountryCode.put("SZL", "sz"); // Eswatini
        currencyToCountryCode.put("FKP", "fk"); // Falkland Islands
        currencyToCountryCode.put("GIP", "gi"); // Gibraltar
        currencyToCountryCode.put("KYD", "ky"); // Cayman Islands
        currencyToCountryCode.put("LSL", "ls"); // Lesotho
        currencyToCountryCode.put("LRD", "lr"); // Liberia
        currencyToCountryCode.put("MGA", "mg"); // Madagascar
        currencyToCountryCode.put("MWK", "mw"); // Malawi
        currencyToCountryCode.put("MVR", "mv"); // Maldives
        currencyToCountryCode.put("MNT", "mn"); // Mongolia
        currencyToCountryCode.put("MOP", "mo"); // Macau
        currencyToCountryCode.put("MRO", "mr"); // Mauritania
        currencyToCountryCode.put("MKD", "mk"); // North Macedonia
        currencyToCountryCode.put("KPW", "kp"); // North Korea
        currencyToCountryCode.put("SOS", "so"); // Somalia
        currencyToCountryCode.put("STD", "st"); // São Tomé
        currencyToCountryCode.put("SHP", "sh"); // St Helena
        currencyToCountryCode.put("KMF", "km"); // Comoros
        currencyToCountryCode.put("YER", "ye"); // Yemen
        currencyToCountryCode.put("ZWD", "zw"); // Zimbabwe
        currencyToCountryCode.put("BMD", "bm"); // Bermuda
    }
    
    /**
     * Get primary flag image URL for a currency code (Flagpedia.net)
     * @param currencyCode 3-letter currency code (e.g., "USD")
     * @return URL string to flag image
     */
    public static String getFlagUrlForCurrency(String currencyCode) {
        String countryCode = currencyToCountryCode.get(currencyCode);
        if (countryCode != null) {
            return FLAG_BASE_URL_PRIMARY + countryCode + FLAG_FORMAT;
        }
        // Return placeholder for unknown currencies
        return FLAG_BASE_URL_PRIMARY + "xx" + FLAG_FORMAT;
    }
    
    /**
     * Get fallback flag image URL for a currency code (flagcdn.com)
     * Used when primary source fails
     * @param currencyCode 3-letter currency code (e.g., "USD")
     * @return Fallback URL string to flag image
     */
    public static String getFlagUrlFallback(String currencyCode) {
        String countryCode = currencyToCountryCode.get(currencyCode);
        if (countryCode != null) {
            return FLAG_BASE_URL_FALLBACK + countryCode + FLAG_FORMAT;
        }
        return FLAG_BASE_URL_FALLBACK + "xx" + FLAG_FORMAT;
    }
    
    /**
     * Check if flag exists for currency
     */
    public static boolean hasFlagForCurrency(String currencyCode) {
        return currencyToCountryCode.containsKey(currencyCode);
    }
    
    /**
     * Get country code for currency (for debugging)
     */
    public static String getCountryCodeForCurrency(String currencyCode) {
        return currencyToCountryCode.getOrDefault(currencyCode, "xx");
    }
    
    /**
     * Get flag emoji for a currency code (for Maps and text contexts)
     * This converts country code to Unicode regional indicator emoji
     * @param currencyCode 3-letter currency code (e.g., "USD")
     * @return Flag emoji string
     */
    public static String getFlagForCurrency(String currencyCode) {
        String countryCode = currencyToCountryCode.get(currencyCode);
        if (countryCode != null) {
            // Convert country code to regional indicator emoji
            // e.g., "us" -> 🇺🇸
            return countryCodeToEmoji(countryCode);
        }
        return "🏳️"; // White flag for unknown
    }
    
    /**
     * Convert ISO country code to flag emoji
     * Uses Unicode Regional Indicator Symbols
     */
    private static String countryCodeToEmoji(String countryCode) {
        if (countryCode == null || countryCode.length() != 2) {
            return "🏳️";
        }
        
        countryCode = countryCode.toUpperCase();
        int firstChar = Character.codePointAt(countryCode, 0) - 0x41 + 0x1F1E6;
        int secondChar = Character.codePointAt(countryCode, 1) - 0x41 + 0x1F1E6;
        
        return new String(Character.toChars(firstChar)) + new String(Character.toChars(secondChar));
    }
    
    /**
     * Get currency symbol for a currency code
     * @param currencyCode 3-letter currency code (e.g., "USD")
     * @return Currency symbol (e.g., "$")
     */
    public static String getCurrencySymbol(String currencyCode) {
        switch (currencyCode) {
            // Major currencies
            case "USD": return "$";
            case "EUR": return "€";
            case "GBP": return "£";
            case "JPY": return "¥";
            case "CNY": return "¥";
            case "INR": return "₹";
            case "RUB": return "₽";
            case "KRW": return "₩";
            case "BRL": return "R$";
            case "ZAR": return "R";
            case "TRY": return "₺";
            case "CHF": return "Fr";
            case "SEK": return "kr";
            case "NOK": return "kr";
            case "DKK": return "kr";
            case "PLN": return "zł";
            case "THB": return "฿";
            case "IDR": return "Rp";
            case "MYR": return "RM";
            case "PHP": return "₱";
            case "CZK": return "Kč";
            case "ILS": return "₪";
            case "MXN": return "$";
            case "ARS": return "$";
            case "CLP": return "$";
            case "COP": return "$";
            case "PEN": return "S/";
            case "AUD": return "A$";
            case "NZD": return "NZ$";
            case "CAD": return "C$";
            case "SGD": return "S$";
            case "HKD": return "HK$";
            case "AED": return "د.إ";
            case "SAR": return "﷼";
            case "QAR": return "﷼";
            case "KWD": return "د.ك";
            case "BHD": return "د.ب";
            case "OMR": return "﷼";
            case "EGP": return "£";
            case "PKR": return "₨";
            case "BDT": return "৳";
            case "LKR": return "Rs";
            case "NPR": return "Rs";
            case "VND": return "₫";
            case "UAH": return "₴";
            case "HUF": return "Ft";
            case "RON": return "lei";
            case "BGN": return "лв";
            case "HRK": return "kn";
            case "ISK": return "kr";
            
            // African currencies
            case "NGN": return "₦";
            case "GHS": return "₵";
            case "KES": return "KSh";
            case "UGX": return "USh";
            case "TZS": return "TSh";
            case "ETB": return "Br";
            case "MAD": return "د.م.";
            case "DZD": return "د.ج";
            case "TND": return "د.ت";
            case "LYD": return "ل.د";
            case "AOA": return "Kz";
            case "ZMW": return "ZK";
            case "BWP": return "P";
            case "MUR": return "₨";
            case "SCR": return "₨";
            
            // Latin American currencies
            case "UYU": return "$U";
            case "PYG": return "₲";
            case "BOB": return "Bs.";
            case "VES": return "Bs.";
            case "DOP": return "RD$";
            case "GTQ": return "Q";
            case "HNL": return "L";
            case "NIO": return "C$";
            case "CRC": return "₡";
            case "PAB": return "B/.";
            case "JMD": return "J$";
            case "TTD": return "TT$";
            case "BBD": return "Bds$";
            case "BSD": return "B$";
            case "BZD": return "BZ$";
            case "XCD": return "EC$";
            
            // Asian currencies
            case "AFN": return "؋";
            case "AMD": return "֏";
            case "AZN": return "₼";
            case "GEL": return "₾";
            case "KZT": return "₸";
            case "UZS": return "сўм";
            case "KGS": return "с";
            case "TJS": return "ЅМ";
            case "TMT": return "m";
            case "MNT": return "₮";
            case "MMK": return "K";
            case "LAK": return "₭";
            case "KHR": return "៛";
            case "BND": return "B$";
            case "TWD": return "NT$";
            case "MOP": return "MOP$";
            
            // Other currencies
            case "ALL": return "L";
            case "BAM": return "KM";
            case "MKD": return "ден";
            case "RSD": return "дин";
            case "MDL": return "L";
            case "BYN": return "Br";
            case "IQD": return "ع.د";
            case "JOD": return "د.ا";
            case "LBP": return "ل.ل";
            case "SYP": return "£";
            case "YER": return "﷼";
            
            // Default
            default: return currencyCode;
        }
    }
}
