Workspace



README.md


🤖 Alpha Trader Bot | ربات تریدر آلفا
An open-source, Persian-first Android auto-trading companion for MetaTrader 4/5, prop-firm accounts and scalping strategies — built with Kotlin & Jetpack Compose.

License: MIT
Platform
Language

🇬🇧 English · 🇮🇷 فارسی

🇬🇧 English
Alpha Trader is a mobile-first, open-source toolkit for automated retail trading. It combines MetaTrader 4/5 account management, prop-firm risk control and AI-assisted strategies in a single Android app — fully localized in Persian, for a community that has almost no quality open-source trading tools.

✨ Features
📊 Dashboard — live overview of accounts, equity and open trades
🏦 Accounts & Brokers — manage multiple MT4/MT5 accounts, brokers (incl. xChief) and prop-firm challenges
🤖 Four built-in strategy engines:
Micro-Profit Accumulator — scalps 3–8 pips with auto-compounding
Smart Money Concepts (SMC) Scalper — order blocks (H1/M15) & liquidity hunting
Safe Grid Scalper — low-risk grid orders in ranging markets with drawdown control
Trend & Breakout Master — channel & trendline breakouts on gold and FX pairs
📈 Candlestick chart for in-app market view
🎯 Prop Firm Gauge — tracks daily & overall drawdown against prop-firm rules
🧾 Logs & Analytics — full trade journal and performance stats
🌐 Fully Persian UI — built for non-programmer traders
📸 Screenshots
<!-- 📷 Add screenshots here: create a folder `docs/screenshots/` in the repo, upload your images (Add file → Upload files), then replace these lines, e.g.: <img src="docs/screenshots/dashboard.png" width="250"> <img src="docs/screenshots/strategies.png" width="250"> -->
Coming soon.

🛠 Tech Stack
Kotlin + Jetpack Compose (Material 3)
Room (SQLite) for local persistence
MVVM architecture (Repository + ViewModel)
Kotlin Coroutines & Flow
KSP, Roborazzi & Robolectric for testing
📂 Project Structure
text

app/src/main/java/com/example/
├── data/
│   ├── local/          # Room entities & DAOs (accounts, trades, strategies, logs)
│   └── repository/     # TraderRepository
├── ui/
│   ├── components/     # CandlestickChart, PropFirmGauge
│   ├── screens/        # Dashboard, Accounts, Strategies, Chart, Logs
│   └── TraderViewModel.kt
🚀 Getting Started
Clone the repo:
Bash

git clone https://github.com/2rnikasahel/trader.git
Open it in Android Studio (latest stable).
Let Gradle sync, then run on an emulator or physical device.
🗺 Roadmap
 MQL4/MQL5 Expert Advisor bridge to live MetaTrader terminals
 Broker API abstraction layer
 Backtesting engine with historical data
 CI/CD pipeline & expanded test coverage
 Bilingual UI (English alongside Persian)
 Public release on F-Droid / Google Play
🤝 Contributing
Issues and pull requests are welcome — in Persian or English! If you'd like to help with the MT4/MT5 bridge, backtesting engine or translations, please open an issue first so we can coordinate.

⚠️ Disclaimer
This project is for educational purposes only. Trading forex/CFDs carries a high risk of losing money. Nothing here is financial advice. Always test strategies on a demo account first.

📄 License
Released under the 
MIT License
.

🇮🇷 فارسی
ربات تریدر آلفا یک اپلیکیشن اندرویدی متن‌باز برای معاملات خودکار است که مدیریت حساب‌های متاتریدر ۴ و ۵، کنترل ریسک حساب‌های پراپ‌فرم و استراتژی‌های هوشمند را در یک اپ موبایل جمع کرده — تماماً به زبان فارسی و برای تریدرهایی که ابزار متن‌باز باکیفیت در دسترسشان نیست.

✨ قابلیت‌ها
📊 داشبورد — نمای زنده حساب‌ها، موجودی و معاملات باز
🏦 مدیریت حساب‌ها و بروکرها — پشتیبانی از MT4/MT5، بروکر xChief و حساب‌های پراپ
🤖 چهار استراتژی داخلی:
رشد سود خرد — اسکلپ ۳ تا ۸ پیپ با سود مرکب خودکار
اسکلپر SMC — اوردربلاک‌های H1/M15 و شکار نقدینگی
گرید کم‌ریسک — سفارشات شبکه‌ای در بازار رنج با کنترل دراوداون
شکارچی شکست سطح — شکست کانال و خطوط روند طلا و جفت‌ارزها
📈 چارت کندل‌استیک داخل اپ
🎯 گیج پراپ‌فرم — پایش دراوداون روزانه و کلی بر اساس قوانین پراپ‌فرم‌ها
🧾 لاگ و آنالیتیکس — ژورنال کامل معاملات و آمار عملکرد
🌐 رابط کاملاً فارسی — مناسب تریدرهای غیربرنامه‌نویس
🛠 تکنولوژی‌ها
کاتلین، Jetpack Compose، دیتابیس Room، معماری MVVM و Coroutines/Flow

🚀 اجرا
۱. ریپو را کلون کنید، ۲. در Android Studio باز کنید، ۳. بعد از سینک Gradle روی امولاتور یا گوشی اجرا کنید.

🗺 نقشه راه
اتصال به متاتریدر از طریق اکسپرت MQL4/MQL5 ● موتور بک‌تست ● نسخه دوزبانه ● انتشار در F-Droid و گوگل‌پلی

🤝 مشارکت
ایشو و پول‌ریکوئست (فارسی یا انگلیسی) خوشحالمون می‌کنه! برای کمک در بخش پل متاتریدر، بک‌تست یا ترجمه، اول یک Issue باز کنید.

⚠️ سلب مسئولیت
این پروژه صرفاً جنبه آموزشی دارد. معامله‌گری ریسک بالایی دارد و هیچ‌کدام از محتوای این پروژه توصیه مالی نیست. همیشه اول روی حساب دمو تست کنید.

📄 لایسنس
تحت لایسنس 
MIT
 منتشر شده است.
