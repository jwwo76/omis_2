# OMIS class and scenario map

This map covers the AI access marketplace in the lab report and its diagrams. Figure numbers match the supplied documents. The Russian labels in the tables are the original UML names. Code, comments, configuration, and tests use English. The application screens and user messages use Russian.

## Run the application

From the project directory on Windows:

~~~powershell
.\run.cmd
~~~

Open [OMIS](http://127.0.0.1:8080). The login screen has buttons for the demo buyer, seller, and administrator. You can also sign in as `buyer@omis.local`, `seller@omis.local`, or `admin@omis.local` with the password `demo1234`. Regular registration grants both buyer and seller access.

JDK 21 and Maven are needed to build from source. The Windows launcher uses the local copies in `.tools` when available, and builds the JAR if it is missing. To rebuild after source changes:

~~~shell
mvn clean package
java -jar target/model-marketplace-1.0.0.jar
~~~

The default profile stores data in `data/omis.mv.db` using H2. For PostgreSQL, create an empty `omis` database and give the application user permission to create tables. Set the administrator password before the first launch against that database.

~~~powershell
$env:OMIS_DB_URL = 'jdbc:postgresql://localhost:5432/omis'
$env:OMIS_DB_USER = 'omis'
$env:OMIS_DB_PASSWORD = '<database password>'
$env:OMIS_ADMIN_PASSWORD = '<administrator password>'
.\run.cmd --spring.profiles.active=postgres
~~~

Set `OMIS_DEMO=true` to seed demo accounts and offers in an empty PostgreSQL database. See [the default configuration](src/main/resources/application.properties) and [the PostgreSQL profile](src/main/resources/application-postgres.properties).

## UML types

The line number points to the type declaration. Each operation link points to its Java declaration. Where an operation has more than one implementation signature, the links include the corresponding line numbers.

| UML type | Java type and file | Line | Figures | UML operations and Java methods |
| --- | --- | ---: | --- | --- |
| ЗапускПриложения | [`ApplicationLauncher`](src/main/java/omis/ApplicationLauncher.java#L7) | 7 | 5, 6, 15 | `main` → [`main`](src/main/java/omis/ApplicationLauncher.java#L8)<br>`запустить` → [`launch` at 9](src/main/java/omis/ApplicationLauncher.java#L9) / [`launch` at 12](src/main/java/omis/ApplicationLauncher.java#L12) |
| СборщикПриложения | [`ApplicationAssembler`](src/main/java/omis/ApplicationAssembler.java#L20) | 20 | 5, 6, 10–13 | `собрать` → [`assemble`](src/main/java/omis/ApplicationAssembler.java#L27)<br>`каталог` → [`catalog`](src/main/java/omis/ApplicationAssembler.java#L32)<br>`шлюзИИ` → [`aiGateway`](src/main/java/omis/ApplicationAssembler.java#L39)<br>`контроллерЗапросов` → [`requestController`](src/main/java/omis/ApplicationAssembler.java#L46)<br>`оценки` → [`ratings`](src/main/java/omis/ApplicationAssembler.java#L52)<br>`споры` → [`disputes`](src/main/java/omis/ApplicationAssembler.java#L57) |
| ИнтерфейсПокупателя | [`BuyerInterface`](src/main/java/omis/web/BuyerInterface.java#L23) | 23 | 4–6, 8, 13, 15 | `показатьКаталог` → [`showCatalog`](src/main/java/omis/web/BuyerInterface.java#L50)<br>`показатьПредложение` → [`showOffer`](src/main/java/omis/web/BuyerInterface.java#L75)<br>`купитьДоступ` → [`buyAccess`](src/main/java/omis/web/BuyerInterface.java#L81)<br>`показатьДоступы` → [`showAccessOrders`](src/main/java/omis/web/BuyerInterface.java#L87)<br>`подтвердитьПокупку` → [`showCheckout`](src/main/java/omis/web/BuyerInterface.java#L94)<br>`оплатить` → [`pay`](src/main/java/omis/web/BuyerInterface.java#L102)<br>`отменитьПокупку` → [`cancelPurchase`](src/main/java/omis/web/BuyerInterface.java#L113)<br>`показатьЗаказ` → [`showOrder` at 120](src/main/java/omis/web/BuyerInterface.java#L120) / [`showOrder` at 126](src/main/java/omis/web/BuyerInterface.java#L126)<br>`отправитьЗапрос` → [`submitRequest`](src/main/java/omis/web/BuyerInterface.java#L137)<br>`показатьОтвет` → [`showAnswer`](src/main/java/omis/web/BuyerInterface.java#L149)<br>`показатьОшибку` → [`showError` at 106](src/main/java/omis/web/BuyerInterface.java#L106) / [`showError` at 143](src/main/java/omis/web/BuyerInterface.java#L143) / [`showError` at 155](src/main/java/omis/web/BuyerInterface.java#L155)<br>`создатьОбращение` → [`createCase`](src/main/java/omis/web/BuyerInterface.java#L168) |
| ИнтерфейсПродавца | [`SellerInterface`](src/main/java/omis/web/SellerInterface.java#L19) | 19 | 3, 5, 6, 14 | `показатьКабинет` → [`showDashboard`](src/main/java/omis/web/SellerInterface.java#L38)<br>`подключитьРесурс` → [`connectResource`](src/main/java/omis/web/SellerInterface.java#L52)<br>`создатьПредложение` → [`createOffer`](src/main/java/omis/web/SellerInterface.java#L65)<br>`показатьПродажи` → [`showSales`](src/main/java/omis/web/SellerInterface.java#L72) |
| ИнтерфейсАдминистратора | [`AdministratorInterface`](src/main/java/omis/web/AdministratorInterface.java#L13) | 13 | 3, 5, 6, 13 | `показатьПредложения` → [`showPendingOffers`](src/main/java/omis/web/AdministratorInterface.java#L26)<br>`проверитьПредложение` → [`reviewOffer`](src/main/java/omis/web/AdministratorInterface.java#L32)<br>`показатьОбращения` → [`showSupportCases`](src/main/java/omis/web/AdministratorInterface.java#L40)<br>`рассмотретьОбращение` → [`reviewCase`](src/main/java/omis/web/AdministratorInterface.java#L46) |
| КаталогПредложений | [`OfferCatalog`](src/main/java/omis/service/OfferCatalog.java#L12) | 12 | 5–7, 10, 11 | `получитьПредложения` → [`getOffers`](src/main/java/omis/service/OfferCatalog.java#L22) |
| СервисПокупок | [`PurchaseService`](src/main/java/omis/service/PurchaseService.java#L21) | 21 | 2, 5–7 | `проверитьДоступныйОбъём` → [`checkAvailableUnits`](src/main/java/omis/service/PurchaseService.java#L34)<br>`купитьДоступ` → [`buyAccess`](src/main/java/omis/service/PurchaseService.java#L43)<br>`подтвердитьОплату` → [`confirmPayment` at 55](src/main/java/omis/service/PurchaseService.java#L55) / [`confirmPayment` at 60](src/main/java/omis/service/PurchaseService.java#L60)<br>`рассчитатьВыплату` → [`calculatePayout`](src/main/java/omis/service/PurchaseService.java#L77)<br>`отменитьПокупку` → [`cancelPurchase`](src/main/java/omis/service/PurchaseService.java#L82)<br>`обновитьСрок` → [`expireOrder`](src/main/java/omis/service/PurchaseService.java#L92) |
| СервисПредложений | [`OfferService`](src/main/java/omis/service/OfferService.java#L15) | 15 | 2, 5–7 | `подключитьРесурс` → [`connectResource`](src/main/java/omis/service/OfferService.java#L27)<br>`создатьПредложение` → [`createOffer` at 35](src/main/java/omis/service/OfferService.java#L35) / [`createOffer` at 49](src/main/java/omis/service/OfferService.java#L49)<br>`проверитьПредложение` → [`reviewOffer`](src/main/java/omis/service/OfferService.java#L58) |
| СервисОбращений | [`SupportService`](src/main/java/omis/service/SupportService.java#L14) | 14 | 3, 5, 6 | `создатьОбращение` → [`createCase` at 24](src/main/java/omis/service/SupportService.java#L24) / [`createCase` at 29](src/main/java/omis/service/SupportService.java#L29)<br>`рассмотретьОбращение` → [`reviewCase`](src/main/java/omis/service/SupportService.java#L39) |
| КонтроллерЗапросов | [`RequestController`](src/main/java/omis/service/RequestController.java#L10) | 10 | 4, 5, 8, 9, 12 | `обработатьЗапрос` → [`processRequest`](src/main/java/omis/service/RequestController.java#L24) |
| СеансЗапроса | [`RequestSession`](src/main/java/omis/service/RequestSession.java#L6) | 6 | 4 | `выполнить` → [`execute`](src/main/java/omis/service/RequestSession.java#L16)<br>`завершить` → [`finish`](src/main/java/omis/service/RequestSession.java#L24) |
| ШлюзИИ | [`AiGateway`](src/main/java/omis/service/AiGateway.java#L6) | 6 | 4, 5, 8, 12 | `выполнитьЗапрос` → [`executeRequest`](src/main/java/omis/service/AiGateway.java#L7) |
| УчебныйШлюзИИ | [`TrainingAiGateway`](src/main/java/omis/service/TrainingAiGateway.java#L7) | 7 | 5, 8, 12 | `выполнитьЗапрос` → [`executeRequest`](src/main/java/omis/service/TrainingAiGateway.java#L14) |
| СервисУчёта | [`UsageService`](src/main/java/omis/service/UsageService.java#L11) | 11 | 4, 5, 9 | `учестьРасход` → [`recordUsage`](src/main/java/omis/service/UsageService.java#L21) |
| СтратегияПодбора | [`SelectionStrategy`](src/main/java/omis/service/SelectionStrategy.java#L7) | 7 | 5, 7, 11 | `подобрать` → [`select`](src/main/java/omis/service/SelectionStrategy.java#L8) |
| ОбычныйПодбор | [`DefaultSelection`](src/main/java/omis/service/DefaultSelection.java#L7) | 7 | 5, 7 | `подобрать` → [`select`](src/main/java/omis/service/DefaultSelection.java#L9) |
| ХранилищеПредложений | [`OfferRepository`](src/main/java/omis/storage/OfferRepository.java#L14) | 14 | 5, 7 | `получитьАктивные` → [`findActive`](src/main/java/omis/storage/OfferRepository.java#L23)<br>`найтиПоId` → [`findById`](src/main/java/omis/storage/OfferRepository.java#L27)<br>`сохранить` → [`save`](src/main/java/omis/storage/OfferRepository.java#L44) |
| ХранилищеЗаказов | [`OrderRepository`](src/main/java/omis/storage/OrderRepository.java#L14) | 14 | 4, 5, 7–9, 11 | `найтиПоId` → [`findById`](src/main/java/omis/storage/OrderRepository.java#L23)<br>`найтиПоПокупателю` → [`findByBuyer`](src/main/java/omis/storage/OrderRepository.java#L35)<br>`сохранить` → [`save`](src/main/java/omis/storage/OrderRepository.java#L51)<br>`заблокировать` → [`lock`](src/main/java/omis/storage/OrderRepository.java#L27) |
| ХранилищеЗапросов | [`RequestRepository`](src/main/java/omis/storage/RequestRepository.java#L10) | 10 | 4, 5, 9 | `сохранитьЗапрос` → [`saveRequest`](src/main/java/omis/storage/RequestRepository.java#L21)<br>`сохранить` → [`save` at 17](src/main/java/omis/storage/RequestRepository.java#L17) / [`save` at 22](src/main/java/omis/storage/RequestRepository.java#L22)<br>`история` → [`history`](src/main/java/omis/storage/RequestRepository.java#L25) |
| Пользователь | [`UserAccount`](src/main/java/omis/domain/UserAccount.java#L8) | 8 | 1, 5, 13 | — |
| Ресурс | [`Resource`](src/main/java/omis/domain/Resource.java#L9) | 9 | 1, 5 | `доступен` → [`hasAvailableUnits`](src/main/java/omis/domain/Resource.java#L30)<br>`зарезервировать` → [`reserve`](src/main/java/omis/domain/Resource.java#L34)<br>`освободить` → [`release`](src/main/java/omis/domain/Resource.java#L39) |
| ИИМодель | [`AiModel`](src/main/java/omis/domain/AiModel.java#L8) | 8 | 1, 5, 12 | — |
| Предложение | [`Offer`](src/main/java/omis/domain/Offer.java#L10) | 10 | 1, 5, 7 | `вКаталоге` → [`isListed`](src/main/java/omis/domain/Offer.java#L38)<br>`завершитьПроверку` → [`completeReview`](src/main/java/omis/domain/Offer.java#L42) |
| Заказ | [`AccessOrder`](src/main/java/omis/domain/AccessOrder.java#L11) | 11 | 1, 4, 5, 7–9, 13 | `проверитьДоступ` → [`checkAccess` at 45](src/main/java/omis/domain/AccessOrder.java#L45) / [`checkAccess` at 49](src/main/java/omis/domain/AccessOrder.java#L49)<br>`списатьОбъём` → [`debitUnits`](src/main/java/omis/domain/AccessOrder.java#L74)<br>`проверитьИстечение` → [`expireIfNeeded`](src/main/java/omis/domain/AccessOrder.java#L65)<br>`открытьДоступ` → [`activate`](src/main/java/omis/domain/AccessOrder.java#L83) |
| Платёж | [`Payment`](src/main/java/omis/domain/Payment.java#L10) | 10 | 1, 5 | `подтвердить` → [`confirm`](src/main/java/omis/domain/Payment.java#L28)<br>`отменить` → [`cancel`](src/main/java/omis/domain/Payment.java#L29) |
| Выплата | [`Payout`](src/main/java/omis/domain/Payout.java#L10) | 10 | 1, 5 | — |
| ЗапросКМодели | [`ModelRequest`](src/main/java/omis/domain/ModelRequest.java#L10) | 10 | 1, 4, 5, 9 | — |
| Обращение | [`SupportCase`](src/main/java/omis/domain/SupportCase.java#L11) | 11 | 1, 5, 13 | `закрыть` → [`close`](src/main/java/omis/domain/SupportCase.java#L38) |
| РезультатПроверки | [`CheckResult`](src/main/java/omis/domain/CheckResult.java#L3) | 3 | 6, 7, 8 | `успех` → [`success`](src/main/java/omis/domain/CheckResult.java#L4)<br>`отказ` → [`denied`](src/main/java/omis/domain/CheckResult.java#L5) |
| ОтветМодели | [`ModelResponse`](src/main/java/omis/domain/ModelResponse.java#L3) | 3 | 4, 8, 9, 12 | `выполнен` → [`success`](src/main/java/omis/domain/ModelResponse.java#L4)<br>`отказ` → [`denied`](src/main/java/omis/domain/ModelResponse.java#L8) |
| ПодборПоИсторииПокупок | [`PurchaseHistorySelection`](src/main/java/omis/service/PurchaseHistorySelection.java#L7) | 7 | 10, 11 | `подобрать` → [`select`](src/main/java/omis/service/PurchaseHistorySelection.java#L17) |
| АнализИсторииПокупок | [`PurchaseHistoryAnalysis`](src/main/java/omis/service/PurchaseHistoryAnalysis.java#L12) | 12 | 10, 11 | `определитьПредпочтения` → [`determinePreferences`](src/main/java/omis/service/PurchaseHistoryAnalysis.java#L19) |
| Предпочтения | [`Preferences`](src/main/java/omis/domain/Preferences.java#L6) | 6 | 10, 11 | — |
| МаршрутизаторПровайдеров | [`ProviderRouter`](src/main/java/omis/service/ProviderRouter.java#L6) | 6 | 10, 12 | `выполнитьЗапрос` → [`executeRequest`](src/main/java/omis/service/ProviderRouter.java#L15)<br>`выбратьШлюз` → [`selectGateway`](src/main/java/omis/service/ProviderRouter.java#L19) |
| АдаптерНовогоПровайдера | [`NewProviderAdapter`](src/main/java/omis/service/NewProviderAdapter.java#L6) | 6 | 10, 12 | `выполнитьЗапрос` → [`executeRequest`](src/main/java/omis/service/NewProviderAdapter.java#L8) |
| ИнтерфейсПокупателяСОценками | [`BuyerInterfaceWithRatings`](src/main/java/omis/web/BuyerInterfaceWithRatings.java#L18) | 18 | 10, 13 | `показатьЗаказ` → [`showOrder`](src/main/java/omis/web/BuyerInterfaceWithRatings.java#L33)<br>`оценитьПокупку` → [`ratePurchase`](src/main/java/omis/web/BuyerInterfaceWithRatings.java#L39)<br>`открытьСпор` → [`openDispute`](src/main/java/omis/web/BuyerInterfaceWithRatings.java#L45) |
| ИнтерфейсАдминистратораСоСпорами | [`AdministratorInterfaceWithDisputes`](src/main/java/omis/web/AdministratorInterfaceWithDisputes.java#L16) | 16 | 10, 13 | `показатьОбращения` → [`showSupportCases`](src/main/java/omis/web/AdministratorInterfaceWithDisputes.java#L27)<br>`рассмотретьСпор` → [`reviewDispute`](src/main/java/omis/web/AdministratorInterfaceWithDisputes.java#L32) |
| СервисОценок | [`RatingService`](src/main/java/omis/service/RatingService.java#L11) | 11 | 10, 13 | `создатьОценку` → [`createRating`](src/main/java/omis/service/RatingService.java#L23) |
| СервисСпоров | [`DisputeService`](src/main/java/omis/service/DisputeService.java#L11) | 11 | 10, 13 | `открытьСпор` → [`openDispute`](src/main/java/omis/service/DisputeService.java#L26)<br>`принятьРешение` → [`resolve`](src/main/java/omis/service/DisputeService.java#L33) |
| Оценка | [`Rating`](src/main/java/omis/domain/Rating.java#L9) | 9 | 10, 13 | — |
| Спор | [`Dispute`](src/main/java/omis/domain/Dispute.java#L7) | 7 | 10, 13 | `решить` → [`resolve`](src/main/java/omis/domain/Dispute.java#L20) |
| Роль | [`Role`](src/main/java/omis/domain/Role.java#L5) | 5 | 1, 5 | — |
| Провайдер | [`Provider`](src/main/java/omis/domain/Provider.java#L5) | 5 | 1, 5, 12 | — |
| СтатусЗаказа | [`Statuses.OrderStatus`](src/main/java/omis/domain/Statuses.java#L34) | 34 | 1, 5, 7, 13 | — |
| СтатусРесурса | [`Statuses.ResourceStatus`](src/main/java/omis/domain/Statuses.java#L128) | 128 | 1, 5 | — |
| СтатусПредложения | [`Statuses.OfferStatus`](src/main/java/omis/domain/Statuses.java#L10) | 10 | 5 | — |
| СтатусПлатежа | [`Statuses.PaymentStatus`](src/main/java/omis/domain/Statuses.java#L60) | 60 | 5 | — |
| СтатусВыплаты | [`Statuses.PayoutStatus`](src/main/java/omis/domain/Statuses.java#L84) | 84 | 5 | — |
| СтатусЗапроса | [`Statuses.RequestStatus`](src/main/java/omis/domain/Statuses.java#L106) | 106 | 5 | — |
| СтатусОбращения | [`Statuses.SupportCaseStatus`](src/main/java/omis/domain/Statuses.java#L151) | 151 | 1, 5, 13 | — |

## Supporting types

| Java type and file | Line | Responsibility |
| --- | ---: | --- |
| [`ApplicationSecurity`](src/main/java/omis/ApplicationSecurity.java#L17) | 17 | Spring Security roles, sign-in, and sign-out |
| [`DemoData`](src/main/java/omis/DemoData.java#L21) | 21 | Model catalog, demo accounts, offers, and the example request history |
| [`Data`](src/main/java/omis/storage/Data.java#L15) | 15 | Spring Data JPA repository declarations |
| [`Data.Users`](src/main/java/omis/storage/Data.java#L18) | 18 | Account lookup |
| [`Data.Models`](src/main/java/omis/storage/Data.java#L22) | 22 | Model lookup and ordering |
| [`Data.Resources`](src/main/java/omis/storage/Data.java#L27) | 27 | Seller resources |
| [`Data.Offers`](src/main/java/omis/storage/Data.java#L32) | 32 | Catalog, moderation queue, and seller offers |
| [`Data.Orders`](src/main/java/omis/storage/Data.java#L48) | 48 | Order queries, related sales, and expired reservations |
| [`Data.Requests`](src/main/java/omis/storage/Data.java#L72) | 72 | Request history |
| [`Data.SupportCases`](src/main/java/omis/storage/Data.java#L77) | 77 | Support cases and disputes |
| [`Data.Ratings`](src/main/java/omis/storage/Data.java#L85) | 85 | Purchase ratings |
| [`AccountService`](src/main/java/omis/service/AccountService.java#L14) | 14 | Registration and catalog preferences |
| [`AccountInterface`](src/main/java/omis/web/AccountInterface.java#L16) | 16 | Login, registration, and profile pages |
| [`PurchaseService.ExpirationJob`](src/main/java/omis/service/PurchaseService.java#L112) | 112 | Scheduled access and reservation expiry |
| [`ViewFormatting`](src/main/java/omis/web/ViewFormatting.java#L12) | 12 | Russian labels and number, amount, and expiry formatting |
| [`ScenarioException`](src/main/java/omis/domain/ScenarioException.java#L3) | 3 | Business errors shown by the interface |
| [`WebErrors`](src/main/java/omis/web/WebErrors.java#L11) | 11 | Rendering of business errors |
| [`Statuses`](src/main/java/omis/domain/Statuses.java#L7) | 7 | Order, offer, resource, payment, payout, request, and support status declarations |
| [`DatabaseEnum`](src/main/java/omis/domain/Statuses.java#L175) | 175 | Stable persistence code contract |
| [`EnumCodeConverter`](src/main/java/omis/domain/Statuses.java#L179) | 179 | Shared JPA conversion for status, role, and provider values |
| [`AccessTransactionsTest`](src/test/java/omis/AccessTransactionsTest.java#L37) | 37 | Transactional regression tests |
| [`Provider.JpaConverter`](src/main/java/omis/domain/Provider.java#L23) | 23 | Database codes for `Provider` |
| [`Role.JpaConverter`](src/main/java/omis/domain/Role.java#L23) | 23 | Database codes for `Role` |
| [`Statuses.OfferStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L29) | 29 | Database codes for `Statuses.OfferStatus` |
| [`Statuses.OrderStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L55) | 55 | Database codes for `Statuses.OrderStatus` |
| [`Statuses.PaymentStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L79) | 79 | Database codes for `Statuses.PaymentStatus` |
| [`Statuses.PayoutStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L101) | 101 | Database codes for `Statuses.PayoutStatus` |
| [`Statuses.RequestStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L123) | 123 | Database codes for `Statuses.RequestStatus` |
| [`Statuses.ResourceStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L146) | 146 | Database codes for `Statuses.ResourceStatus` |
| [`Statuses.SupportCaseStatus.JpaConverter`](src/main/java/omis/domain/Statuses.java#L169) | 169 | Database codes for `Statuses.SupportCaseStatus` |

## Scenarios and screens

| Scenario | Screen or action | Implementation |
| --- | --- | --- |
| Register, sign in, sign out | [Registration](src/main/resources/templates/register.html), [login](src/main/resources/templates/login.html), [profile](src/main/resources/templates/profile.html) | [`AccountInterface.showLogin`](src/main/java/omis/web/AccountInterface.java#L34), [`AccountInterface.register`](src/main/java/omis/web/AccountInterface.java#L48), [`ApplicationSecurity.securityFilterChain`](src/main/java/omis/ApplicationSecurity.java#L35) |
| Find and filter active offers by model, task, provider, price, volume, and duration | [Catalog](src/main/resources/templates/catalog.html) | [`BuyerInterface.showCatalog`](src/main/java/omis/web/BuyerInterface.java#L50), [`OfferCatalog.getOffers`](src/main/java/omis/service/OfferCatalog.java#L22) |
| Select and reserve a package | [Offer details](src/main/resources/templates/offer.html) | [`BuyerInterface.buyAccess`](src/main/java/omis/web/BuyerInterface.java#L81), [`PurchaseService.buyAccess`](src/main/java/omis/service/PurchaseService.java#L43) |
| Pay, see a payment error, retry, or cancel the reservation | [Checkout](src/main/resources/templates/checkout.html) | [`BuyerInterface.pay`](src/main/java/omis/web/BuyerInterface.java#L102), [`PurchaseService.confirmPayment`](src/main/java/omis/service/PurchaseService.java#L55), [`PurchaseService.cancelPurchase`](src/main/java/omis/service/PurchaseService.java#L82), [`PurchaseService.expireOrder`](src/main/java/omis/service/PurchaseService.java#L92) |
| View access, remaining balance, expiry, and request history | [My access](src/main/resources/templates/orders.html), [workspace](src/main/resources/templates/workspace.html) | [`BuyerInterface.showOrder`](src/main/java/omis/web/BuyerInterface.java#L120), [`RequestRepository.history`](src/main/java/omis/storage/RequestRepository.java#L25), [`AccessOrder.statusAt`](src/main/java/omis/domain/AccessOrder.java#L59) |
| Check access, call the provider, save the reply, and debit usage | Request form in the [workspace](src/main/resources/templates/workspace.html) | [`RequestController.processRequest`](src/main/java/omis/service/RequestController.java#L24), [`RequestSession.execute`](src/main/java/omis/service/RequestSession.java#L16), [`UsageService.recordUsage`](src/main/java/omis/service/UsageService.java#L21), [`AccessOrder.checkAccess`](src/main/java/omis/domain/AccessOrder.java#L45) |
| Connect a permitted resource, submit an offer, and view sales and payouts | [Seller dashboard](src/main/resources/templates/seller.html), [resource form](src/main/resources/templates/resource-form.html), [offer form](src/main/resources/templates/offer-form.html), [sales](src/main/resources/templates/sales.html) | [`SellerInterface.connectResource`](src/main/java/omis/web/SellerInterface.java#L52), [`SellerInterface.createOffer`](src/main/java/omis/web/SellerInterface.java#L65), [`SellerInterface.showSales`](src/main/java/omis/web/SellerInterface.java#L72), [`PurchaseService.calculatePayout`](src/main/java/omis/service/PurchaseService.java#L77) |
| Review and publish or reject an offer | [Moderation queue](src/main/resources/templates/admin-offers.html) | [`AdministratorInterface.reviewOffer`](src/main/java/omis/web/AdministratorInterface.java#L32), [`OfferService.reviewOffer`](src/main/java/omis/service/OfferService.java#L58) |
| Submit and review a support case for a buyer or seller | [Support](src/main/resources/templates/support.html), [administrator queue](src/main/resources/templates/admin-cases.html) | [`SupportService.createCase`](src/main/java/omis/service/SupportService.java#L24), [`SupportService.reviewCase`](src/main/java/omis/service/SupportService.java#L39) |
| Rank offers using the model, budget, and volume from purchase history | [Profile preferences](src/main/resources/templates/profile.html) | [`PurchaseHistoryAnalysis.determinePreferences`](src/main/java/omis/service/PurchaseHistoryAnalysis.java#L19), [`PurchaseHistorySelection.select`](src/main/java/omis/service/PurchaseHistorySelection.java#L17) |
| Select the provider for the purchased model | Requests in the workspace. Mistral uses the alternative provider | [`ProviderRouter.selectGateway`](src/main/java/omis/service/ProviderRouter.java#L19), [`NewProviderAdapter.executeRequest`](src/main/java/omis/service/NewProviderAdapter.java#L8) |
| Rate a completed purchase, open a dispute, and publish the decision | [Completed access](src/main/resources/templates/workspace.html), [administrator queue](src/main/resources/templates/admin-cases.html) | [`RatingService.createRating`](src/main/java/omis/service/RatingService.java#L23), [`DisputeService.openDispute`](src/main/java/omis/service/DisputeService.java#L26), [`DisputeService.resolve`](src/main/java/omis/service/DisputeService.java#L33) |

Figure 14 is implemented as four interactive pages that share the [layout](src/main/resources/templates/layout.html) and [stylesheet](src/main/resources/static/css/omis.css). The workspace shown in the figure is available through the demo buyer's existing order. The demo seller opens the seller dashboard from the navigation.

## Implementation details

- Spring MVC methods accept form values, the signed-in user, and the view model as needed. They return a template name or redirect. The application assembler configures Spring dependencies and the startup data loader.
- The offer form supplies the price, package volume, and duration. Payment confirmation returns a check result so the interface can follow the success and failure branches in the state diagram.
- The reservation lasts 15 minutes. A confirmed demo payment creates one payout equal to the offer price. Both providers use simulators. New requests charge one demo token per four Unicode code points in the prompt and answer, rounded up.
- The order has one payment and at most one payout and rating. Requests and disputes can have multiple records per order. A support case can optionally link to an order. A dispute is a subtype of support case.
- The Java enums have English names. Their persistence converters keep the original database codes so an existing database can keep its records.
- The airport process in the final figure is a separate exercise.

## Verification

Run `mvn test` to execute [AccessTransactionsTest.java](src/test/java/omis/AccessTransactionsTest.java). It covers competing purchases for the same resource, repeated payment, competing requests, transactional rollback, expired access, and scheduled release of unpaid reservations.
