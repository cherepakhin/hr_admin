### Заготовка для UI проектов со Spring Boot Web и FreeMarker

[О проекте в общем](#about_project)<br/>
[Экраны](#screens)<br/>
[Создание maven wrapper](#maven_wrapper)<br/>
[ModelAndView](#model_and_view)<br/>
[CheckStyle](#checkstyle)<br/>
[Тестирование](#testing)<br/>
[Покрытие тестами](#test_coverage)<br/>
[Кэширование](#caching)<br/>
[Сборка](#build)<br/>
[Запуск](#start)<br/>
[Использование](#use)<br/>
[Spring Boot Actuator](#actuator)<br/>
[Проброс через Apache HTTPS](#map_https)<br/>
[Разное](#other)<br/>
[О Freemarker](#freemarker)<br/>
[О HTTPS](#https_create)<br/>
[Перенаправление HTTPS трафика через apache2](#map_to_apache2)<br/>
[Ссылки](#links)<br/>
[Разное](#comments)<br/>
[Стили](#styles)<br/>
[Тестирование снаружи](#test_out)<br/>
[TODO](#todo)<br/>
[Удаление в JS](#delete_js)<br/>
[Ветки](#branches)<br/>
[История](#history)<br/>
[PageSpeedInsights - Инструмент тестирования скорости загрузки и __качества__ html разметки](#PageSpeedInsights)<br/>
[Диалоги](#dialogs)<br/>
[Экраны для мобильных устройств](#mobile_screens)<br/>
[Включение логирование SQL запросов в application.yaml](#sql_logs)<br/>
[Запуск как сервис в Linux](#linux_service)<br/>
[Подключение к MCP сервису для VS Code](#mcp_vscode)<br/>
[Задание RULES для gigacode агента](#rules_agent)<br/>
[GigaIde в облаке](#gigaide_cloud)<br/>
[Ввод голосом](#voice_input)<br/>
[Об авторизации](#about_auth)<br/>
[Загрузка файлов](#load_files)<br/>

<a id="about_project"></a>
### О проекте в общем

Git репозиторий [https://github.com/cherepakhin/hr_admin.git](https://github.com/cherepakhin/hr_admin.git).

Java 17:

````shell
export JAVA_HOME=/usr/lib/jvm/java-1.17.0-openjdk-amd64
````

Открыть [http://127.0.0.1:8989/hradmin/](http://127.0.0.1:8989/hradmin/)

URL для разработки [http://127.0.0.1:8089/hradmin/employees/](http://127.0.0.1:8089/hradmin/employees/)

Развернуто на [https://v.perm.ru/hradmin/](https://v.perm.ru/hradmin/).

Основная цель __ТОЛЬКО FRONTEND__.

- В качестве template использован __Freemarker__ (__spring-boot-starter-freemarker__).
- Простой CRUD. База данных __H2__.
- Использован __Tailwind__ - CSS-фреймворк для оформления интерфейсов.
- При тестировании использован __AssertJ__.
- Использован __GigaChat__.
- тесты в __BDD__ стиле с __Mockito__ в EmployeeControllerTest.java
- __DataJpaTest__ в EmployeeRepositoryTest.java

<a id="screens"></a>
### Экраны
Основной экран в виде карточек:

![doc/hr_admin.png](doc/hr_admin.png)

Список сотрудников в виде таблицы с сортировкой и СВЕРНУТОЙ панелью:

![doc/list_employees.png](doc/list_employees.png)

Список сотрудников в виде таблицы с сортировкой и РАЗВЕРНУТОЙ панелью:

![doc/show_panel.png](doc/show_panel.png)

Диалог ввода сотрудника:

![doc/add_employee.png](doc/add_employee.png)

Диалог изменение данных сотрудника:

![doc/edit_employee.png](doc/edit_employee.png)

Список должностей:

![doc/positions.png](doc/positions.png)

Редатирование должности:

![doc/edit_position.png](doc/edit_position.png)

Экранные формы для мобильных устройств: [doc/mobile_screens/](doc/mobile_screens/)

<a id="maven_wrapper"></a>
### Создание maven wrapper

````shell
mvn -N wrapper:wrapper -Dmaven=3.9.9
````

````shell
./mvnw --version
````

````text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: /home/vasi/.m2/wrapper/dists/apache-maven-3.9.9/3477a4f1
Java version: 17.0.17, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.14.0-37-generic", arch: "amd64", family: "unix"

````

<a id="checkstyle"></a>
### CheckStyle

Для проверки стиля кода используется плагин __maven-checkstyle-plugin__. Включен в __pom.xml__.

````xml
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-checkstyle-plugin</artifactId>
				<version>3.6.0</version>
				<configuration>
					<configLocation>config/checkstyle/checkstyle.xml</configLocation>
				</configuration>
				<executions>
					<execution>
						<id>validate</id>
						<phase>validate</phase>
						<goals>
							<goal>check</goal>
						</goals>
					</execution>
				</executions>
			</plugin>
````

Можно запустить через [./checkstyle.sh](./checkstyle.sh):

````shell
./mvnw checkstyle:check
````

Результат в консоли:

````text
[INFO] --- checkstyle:3.6.0:check (default-cli) @ hradmin ---
[INFO] You have 0 Checkstyle violations.
[INFO] ------------------------------------------------------------------------
````

<a id="model_and_view"></a>
### ModelAndView

В стандартном подходе Spring Boot Web должны возвращаться __ModelAndView__:

````java
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("catalog/products")
public class ProductController {
    
    @GetMapping("list")
    ModelAndView list() {
        return new ModelAndView("catalog/products/list", 
            Map.of("products", this.productRepository.findAll()), 
            HttpStatus.OK);
    }
}
````

В этом проекте возвращаются имена __view__. 

Внедрение значений в html файлы осуществляется через __Model__ [EmployeeController.java](src/main/java/ru/perm/v/hradmin/controller/EmployeeController.java) и 
возврат имени view (не ModelAndVew) 

````java
	@RequestMapping(value = "/employees/new", method = RequestMethod.GET)
	public String showCreateForm(Model model) {
		log.info("showCreateForm");
		model.addAttribute("employee", new Employee());
		model.addAttribute("positions", positionRepository.findAll());
		log.info("/employees/new: from page={}", currentIndexPage);
		return "create_employee"; // имя template из src/main/resources/templates
	}
````

Пример использования __positions__ из примера выше в форме [src/main/resources/templates/create_employee.ftlh](src/main/resources/templates/create_employee.ftlh):

````html
                    <!-- Position -->
                    <div>
                        <label for="position_id">Должность</label>
                        <select
                            id="position_id"
                            name="position.id"
                            class="border border-gray-300 shadow-sm py-2 px-3 focus:ring-0 focus:ring-sky-500 focus:outline-none combo-btn"
                            style="width: 12em; padding-left: 1em; padding-right: 1em;"
                            required>
                            <#list positions as pos> <!-- Пример использования positions -->
                                <option value="${pos.id}">${pos.name}</option>
                            </#list>
                        </select>
                    </div>

````

При этом подходе есть особенности тестирования. Пример:

````java
    @Test
    public void shouldShowEditFormForExistingEmployee() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john.doe@example.com", position);
        employee.setId(1L);

        given(employeeRepository.findById(1L)).willReturn(Optional.of(employee));
        given(positionRepository.findAll()).willReturn(List.of(position));

        // When & Then
        mockMvc.perform(get("/employees/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit_employee"))
                .andExpect(model().attributeExists("employee", "positions"))
                .andExpect(model().attribute("employee", employee));
    }
````

Обращение из __файлов шаблонов (*.ftlh)__ к ресурсам __src/resource/static/__ (__STATIC!!!__) происходит через переменную __springMacroRequestContext.contextPath__.
__STATIC__ ресурсы копируются в корневую папку __classes__ проекта при сборке (см. jar). 
Через эту переменную __FreeMarker(!!!)__ получает контекстный путь.

````html
<link href="${springMacroRequestContext.contextPath}/css/hradmin.css" rel="stylesheet">
````

Пример из [src/resource/templates/positions.ftlh](src/resource/templates/positions.ftlh):

````
<head>
    <!-- Tailwind CSS via CDN -->
    <script src="${springMacroRequestContext.contextPath}/js/tailwind.js"></script>

    <!-- Alpine.js for interactivity -->
    <!--<script src="https://unpkg.com/alpinejs@3.x.x/dist/cdn.min.js" defer></script>-->
    <script src="${springMacroRequestContext.contextPath}/js/cdn.min.js" defer></script>
...
````

<a id="testing"></a>
### Тестирование

````shell
export JAVA_HOME=/usr/lib/jvm/java-1.17.0-openjdk-amd64
./mvnw clean test
````

При тестировании с MockMVC, подстановка bean в модель страницы можно выполнить вручную с помощью __.flashAttr__:

````java
		ResultActions result = mockMvc.perform(post("/employees/")
				.flashAttr("positions", asList(position1)) // подстановка в модель аттрибута positions как asList(position1) !!!
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.param("firstName", "0123456789_0123456789_0123456789_0123456789")  // > 15 символов
				.param("lastName", "LastName")
				.param("email", "user@example.com")
				.param("position.id", "1"));
````

<a id="test_coverage"></a>
### Покрытие тестами

Подключен плагин JaCoCo report для создания отчета покрытия тестами.

Для генерации отчета выполнить (__ОБЯЗАТЕЛЬНО__ проверить версию Java! export JAVA_HOME=/usr/lib/jvm/java-1.17.0-openjdk-amd64 ):

````shell
./mvnw jacoco:report
````

Отчет в [target/site/jacoco/index.html](target/site/jacoco/index.html).

<a id="caching"></a>
### Кэширование

В проекте включено кэширование данных о должностях через Spring Cache (SimpleCache).

Включено в [ValidationConfig.java](src/main/java/ru/perm/v/hradmin/config/ValidationConfig.java):

````java
@Configuration
@EnableCaching
public class ValidationConfig {
````

Кэширование настроено в [PositionService.java](src/main/java/ru/perm/v/hradmin/service/PositionService.java):

- `getAllPositions()` — `@Cacheable("positions")` — кэширует список всех должностей
- `getPositionById(Long id)` — `@Cacheable(value = "positions", key = "#id")` — кэширует отдельную должность по ID
- `createPosition()` — `@CacheEvict("positions")` — очищает кэш при создании
- `updatePosition()` — `@CacheEvict(value = "positions", key = "#id")` — очищает кэш при обновлении
- `deletePosition()` — `@CacheEvict(value = "positions", key = "#id")` — очищает кэш при удалении

Настройка кэша в [application.yaml](src/main/resources/application.yaml):

````yaml
spring:
  cache:
    simple:
      cache-names: positions
      time-to-live: 300000
````

Время жизни кэша — 5 минут (300000 мс).

Тесты покрытия кэширования в [PositionServiceCachingTest.java](src/test/java/ru/perm/v/hradmin/service/PositionServiceCachingTest.java).

#### Почему не кэшируются сотрудники

Сервис [EmployeeService](src/main/java/ru/perm/v/hradmin/service/EmployeeService.java) не использует кэширование.

Причины:

1. **Paginated запросы** — `getAllEmployees(Pageable)` возвращает `Page<Employee>`, где ключ кэша должен включать номер страницы, размер страницы и поле сортировки. Это создаёт множество вариаций ключей для одного запроса.

2. **Частые изменения** — сотрудники создаются, обновляются и удаляются значительно чаще, чем должности. Кэш быстро устаревает и требует частой инвалидации.

3. **Динамический поиск** — `searchEmployees` поддерживает 4 фильтра (firstName, lastName, positionIds, email) с неограниченным количеством комбинаций. Кэширование всех комбинаций приведёт к раздуванию кэша и низкой вероятности попадания (cache miss).

4. **Ключ кэша** — для `getEmployeeById` можно добавить `@Cacheable`, но при наличии `updateEmployee` и `deleteEmployee` требуется `@CacheEvict` с правильным ключом, что усложняет код и увеличивает риск рассинхронизации кэша с БД.

Должности кэшируются, потому что:
- Меняются редко (создание/удаление/переименование)
- Имеют простой ключ — `id` или `Sort`
- Высокий cache hit rate при низком риске устаревания

<a id="build"></a>
### Сборка

````shell
./mvnw clean package
````

Собранный __FAT__ jar будет в target/hr-admin-0.1.0.jar

Использован __org.springframework.boot:spring-boot-maven-plugin__ .

Так же есть [Jenkinsfile](Jenkinsfile)

В Jenkinsfile клонирование из ветки __main__:

````shell
sh 'rm -rf hr_admin; git clone https://github.com/cherepakhin/hr_admin'
````

клонирование из ветки __v0.0.7__:

````shell
git clone -b v0.0.7 https://github.com/cherepakhin/hr_admin
````

<a id="start"></a>
### Запуск

````shell
 /usr/lib/jvm/java-1.17.0-openjdk-amd64/bin/java -jar target/hr-admin-0.1.0.jar
````

Запуск на другом порту:

````shell
/usr/lib/jvm/java-1.17.0-openjdk-amd64/bin/java -jar target/hr-admin-0.1.0.jar --server.port=8089
````

<a id="use"></a>
### Использование

Открыть [http://127.0.0.1:8089/hradmin/employees/](http://127.0.0.1:8089/hradmin/employees/)

(см. application.yaml)

Для запуска выполнить на v.perm.ru:

````shell
/usr/lib/jvm/java-17-openjdk-amd64/bin/java -jar ./hr-admin-0.1.0.jar  --server.port=8089
````

Открыть [https://v.perm.ru:8089/](https://v.perm.ru:8089/)
(проверено 29/03/26 на другом компьютере. Открывается с предупреждением о сертификате.)

Ниже более лучший вариант без заморочек с сертификатами.

<a id="actuator"></a>
### Spring Boot Actuator

Actuator включён в `pom.xml` (`spring-boot-starter-actuator`) и настроен в `application.yaml`:

````yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
````

Базовый URL: `http://localhost:8989/hradmin/actuator`

Доступные эндпоинты:

| Эндпоинт | Описание |
|---|---|
| `GET /actuator` | Список всех доступных эндпоинтов |
| `GET /actuator/health` | Статус приложения (с деталями) |
| `GET /actuator/info` | Информация о приложении |
| `GET /actuator/metrics` | Список всех метрик |
| `GET /actuator/metrics/jvm.memory.used` | Использованная память JVM |
| `GET /actuator/metrics/system.cpu.usage` | Загрузка CPU |

Примеры:

````shell
# Проверить здоровье приложения
curl http://localhost:8989/hradmin/actuator/health

# Загрузка CPU
curl http://localhost:8989/hradmin/actuator/metrics/system.cpu.usage

# Пример ответа
# {"measurements":[{"statistic":"VALUE","value":0.247}]}
# 0.247 = 24.7% загрузки CPU

# Все метрики
curl http://localhost:8989/hradmin/actuator/metrics
````

<a id="map_https"></a>
### Проброс через Apache HTTPS

Размещено на [https://v.perm.ru/hradmin/](https://v.perm.ru/hradmin/)

Работа через HTTPS сделана с помощью проксирования через apache2. В приложении никаких настроек на HTTPS __нет__.

В [doc/https/](doc/https/) другая (неудавшаяся) настройка на HTTPS. 

Через __Apache proxy__ настройка проще. Примеры смотри в [doc/https/000-default-le-ssl.conf](doc/https/000-default-le-ssl.conf)

Настройка apache2 (см. # Проксирование запросов для Spring Boot приложения hr_admin (работает по HTTP на localhost:8089)):

````text
root@v:/etc/apache2/sites-available# cat 000-default-le-ssl.conf 
<IfModule mod_ssl.c>
    <VirtualHost *:443>
	# The ServerName directive sets the request scheme, hostname and port that
	# the server uses to identify itself. This is used when creating
	# redirection URLs. In the context of virtual hosts, the ServerName
	# specifies what hostname must appear in the request's Host: header to
	# match this virtual host. For the default virtual host (this file) this
	# value is not decisive as it is used as a last resort host regardless.
	# However, you must set it for any further virtual host explicitly.
	ServerName v.perm.ru

	ServerAdmin vasi.che@gmail.com
	DocumentRoot /var/www/main/

	# Available loglevels: trace8, ..., trace1, debug, info, notice, warn,
	# error, crit, alert, emerg.
	# It is also possible to configure the loglevel for particular
	# modules, e.g.
	LogLevel debug

	ErrorLog ${APACHE_LOG_DIR}/error.log
	CustomLog ${APACHE_LOG_DIR}/access.log combined

	# For most configuration files from conf-available/, which are
	# enabled or disabled at a global level, it is possible to
	# include a line for only one particular virtual host. For example the
	# following line enables the CGI configuration for this host only
	# after it has been globally disabled with "a2disconf".
	#Include conf-available/serve-cgi-bin.conf

	ServerName v.perm.ru
	SSLEngine on
	
	#SSLProxyEngine On
	#ProxyPreserveHost on
	#ProxyRequests off
	
	SSLCertificateFile /etc/letsencrypt/live/v.perm.ru/cert.pem
	#SSLCertificateFile /etc/letsencrypt/live/v.perm.ru/cert.pem
	SSLCertificateChainFile /etc/letsencrypt/live/v.perm.ru/fullchain.pem
	SSLCertificateKeyFile /etc/letsencrypt/live/v.perm.ru/privkey.pem
	SSLCACertificateFile /etc/letsencrypt/live/v.perm.ru/chain.pem
	Include /etc/letsencrypt/options-ssl-apache.conf


	# Проксирование запросов на Spring Boot (работает по HTTP на localhost:8088)
	ProxyPreserveHost On
	# hradmin
	ProxyPass        /hradmin http://localhost:8989/hradmin
	ProxyPassReverse /hradmin http://localhost:8989/hradmin

	# wildfly HelloWorld
	# https://v.perm.ru/wildfly/helloworld/HelloWorld
	# Console WildFly not mapped (port 9990). Only local.
	ProxyPass /wildfly/helloworld1 http://192.168.1.20:8080/helloworld1
	ProxyPassReverse /wildfly/helloworld1 http://192.168.1.20:8080/helloworld1
	
	# Передача информации о протоколе (важно для Spring Boot)
	RequestHeader set X-Forwarded-Proto https

	# Дополнительные настройки безопасности и логирования
	Protocols h2 http/1.1
	SSLProtocol all -SSLv3 -TLSv1 -TLSv1.1
	ErrorLog ${APACHE_LOG_DIR}/spring-proxy-error.log
	CustomLog ${APACHE_LOG_DIR}/spring-proxy.log combined

	ProxyPass        /hradmin http://localhost:8989/hradmin
	ProxyPassReverse /hradmin http://localhost:8989/hradmin

	ProxyPreserveHost On
    </VirtualHost>
</IfModule>
````

Логи на сервере смотреть в v.perm.ru:/home/vasi/temp/hradmin/hradmin.log.
Путь указан в [hradmin.service](doc/hradmin.service).

<a id="other"></a>
### Разное

SQL запросы логируются. Для этого сделена настройка:

````text
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
````

Не переносить слова __whitespace-nowrap__: 

````text
<span class="ml-3 whitespace-nowrap">Скрыть панель</span>
````

В контроллерах использовать __RequestMapping__ вместо __GetMapping__. Почему? 
Потому что здесь не простой REST Controller, а управление страницами. Методы те же, но нужна дополнительная функциональность типа "redirect". 

<a id="freemarker"></a>
### О Freemarker

См. [FreeMarkerExamples.md](FreeMarkerExamples.md) — примеры списков, таблиц, макросов и подключения шаблонов.


<a id="https_create"></a>
### HTTPS

````shell
keytool -genkeypair -alias tomcat -keyalg RSA -keystore keystore.p12 -storetype PKCS12 -validity 365 -storepass changeit
````

````shell
$ keytool -genkeypair -alias tomcat -keyalg RSA -keystore keystore.p12 -storetype PKCS12 -validity 365 -storepass changeit
Enter the distinguished name. Provide a single dot (.) to leave a sub-component empty or press ENTER to use the default value in braces.
What is your first and last name?
[Unknown]:  Cherepakhin
What is the name of your organizational unit?
[Unknown]:  Vasili OU       
What is the name of your organization?
[Unknown]:  Vasili Organization
What is the name of your City or Locality?
[Unknown]:  Perm
What is the name of your State or Province?
[Unknown]:  Perm
What is the two-letter country code for this unit?
[Unknown]:  RU
Is CN=Cherepakhin, OU=Vasili OU, O=Vasili Organization, L=Perm, ST=Perm, C=RU correct?
[no]:  yes

Generating 3072-bit RSA key pair and self-signed certificate (SHA384withRSA) with a validity of 365 days
for: CN=Cherepakhin, OU=Vasili OU, O=Vasili Organization, L=Perm, ST=Perm, C=RU
````

Создастся файл ./keystore.p12 
Сохраните его в src/main/resources:

````shell
cp keystore.p12 src/main/resources
````

Добавьте настройки в application.yaml.
````yaml
# Включить HTTPS
server:
  port: 8443
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: changeit
    key-store-type: PKCS12
    key-alias: tomcat
````
Пароль не вводил.

Информация о сертификате при запуске с v.perm.ru [https://www.misterpki.com/keytool-list-certs/](https://www.misterpki.com/keytool-list-certs/):

````text
Common Name (CN)	Cherepakhin
Organization (O)	Vasili Organization
Organizational Unit (OU)	Vasili OU
Common Name (CN)	Cherepakhin
Organization (O)	Vasili Organization
Organizational Unit (OU)	Vasili OU
Issued On	Wednesday, April 1, 2026 at 10:15:07PM
Expires On	Thursday, April 1, 2027 at 10:15:07PM
````

Просмотр keystore:

````shell
$ cat https.sh 
$ keytool -list -keystore src/main/resources/keystore.p12
Enter keystore password: нет пароля

*****************  WARNING WARNING WARNING  *****************
* The integrity of the information stored in your keystore  *
* has NOT been verified!  In order to verify its integrity, *
* you must provide your keystore password.                  *
  *****************  WARNING WARNING WARNING  *****************

Keystore type: PKCS12
Keystore provider: SUN

Your keystore contains 1 entry

Alias name: tomcat
Creation date: Apr 3, 2026
Entry type: PrivateKeyEntry
Certificate chain length: 0

````

````shell
keytool -list -v -alias tomcat -keystore src/main/resources/keystore.p12
pass: пусто

Alias name: tomcat
Creation date: Apr 3, 2026
Entry type: PrivateKeyEntry
Certificate chain length: 0
````

````shell
$ openssl s_client -connect v:443 -showcerts
CONNECTED(00000003)
Can't use SSL_get_servername
depth=2 C = US, O = Internet Security Research Group, CN = ISRG Root X1
verify return:1
depth=1 C = US, O = Let's Encrypt, CN = E7
verify return:1
depth=0 CN = v.perm.ru
verify return:1
---
Certificate chain
 0 s:CN = v.perm.ru
   i:C = US, O = Let's Encrypt, CN = E7
   a:PKEY: id-ecPublicKey, 256 (bit); sigalg: ecdsa-with-SHA384
   v:NotBefore: Feb 16 16:24:34 2026 GMT; NotAfter: May 17 16:24:33 2026 GMT
-----BEGIN CERTIFICATE-----
....
-----END CERTIFICATE-----

1 s:CN = v.perm.ru
   i:C = US, O = Let's Encrypt, CN = E7
   a:PKEY: id-ecPublicKey, 256 (bit); sigalg: ecdsa-with-SHA384
   v:NotBefore: Feb 16 16:24:34 2026 GMT; NotAfter: May 17 16:24:33 2026 GMT
-----BEGIN CERTIFICATE-----
....
-----END CERTIFICATE-----
 2 s:C = US, O = Let's Encrypt, CN = E7
   i:C = US, O = Internet Security Research Group, CN = ISRG Root X1
   a:PKEY: id-ecPublicKey, 384 (bit); sigalg: RSA-SHA256
   v:NotBefore: Mar 13 00:00:00 2024 GMT; NotAfter: Mar 12 23:59:59 2027 GMT
-----BEGIN CERTIFICATE----
....
-----END CERTIFICATE-----
---
Server certificate
subject=CN = v.perm.ru
issuer=C = US, O = Let's Encrypt, CN = E7
...
````

От gigachat:

````text
Запрос:
Работает https сервер apache2 на linux. Есть доступ к нему по https. Есть cert.pem  chain.pem  fullchain.pem  keystore.p12  privkey.pem. Нужно запустить spring boot приложение на этом сервере. Какие настройки нужно сделать в application.yaml этого приложения?

Ответ:
Для запуска Spring Boot-приложения по HTTPS с использованием ваших сертификатов и ключей, настройки в application.yaml будут следующими.

Пример конфигурации для application.yaml

server:
  port: 8443 # или любой другой порт, который вы хотите использовать
  ssl:
    enabled: true
    key-store: /path/to/keystore.p12
    key-store-type: PKCS12
    key-store-password: your_keystore_password # укажите пароль от keystore.p12
    key-alias: your_key_alias # если есть, иначе можно не указывать
Пояснения
key-store: путь к вашему файлу keystore.p12.
key-store-type: тип хранилища ключей. Для .p12 — это PKCS12.
key-store-password: пароль для доступа к keystore.
key-alias: псевдоним ключа внутри keystore (если он есть, иначе можно не указывать).
Если вы хотите использовать отдельные файлы (privkey.pem и fullchain.pem)
Spring Boot также поддерживает конфигурацию через отдельные файлы ключа и сертификата:

server:                 <----- МОЙ ВАРИАНТ
  port: 8443
  ssl:
    enabled: true
    key-store-type: PKCS12
    key-store: /path/to/keystore.p12
    key-store-password: your_keystore_password

# Либо так, если не используете keystore: 
# server:
#   ssl:
#     key-store-type: PKCS12
#     key-store: classpath:keystore.p12
#     key-store-password: your_keystore_password

# Или для отдельных файлов (Spring Boot 2.2+):
# server:
#   ssl:
#     key-store-type: PEM
#     ssl-certificate: file:/path/to/fullchain.pem
#     ssl-key: file:/path/to/privkey.pem
Важно: поддержка отдельных PEM-файлов появилась в Spring Boot 2.2+. Если у вас более старая версия, используйте только keystore.

Рекомендация
Если у вас уже есть keystore.p12, лучше использовать его, так как это наиболее универсальный и поддерживаемый способ для Spring Boot.
````

Запустите приложение.

Теперь доступно по: [https://<IP computer>:8443](https://192.168.1.79:8443)

Если хотите, чтобы HTTP → перенаправлялся на HTTPS, добавьте конфигурацию:
SecurityConfig.java:

````java
package net.guides.springboot2.freemarker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .requiresChannel(channel -> channel
                .requestMatchers(AntPathRequestMatcher.antMatcher("/secure/**"))
                .requiresSecure()
            )
            .authorizeHttpRequests(authz -> authz
                .anyRequest().permitAll()
            )
            .portMapper(mapper -> mapper
                .http(8080).mapsTo(8443)
            );
        return http.build();
    }
}
````

<a id="map_to_apache2"></a>
### Перенаправление HTTPS трафика через apache2

Чтобы не устанавливать сертификаты на каждое приложение на хосте, можно перенаправлять трафик через apache2, который уже имеет сертификаты.

В настройках apache2 есть подобный файл /etc/apache2/sites-available/000-default-ssl.conf. В нем установлены настройки для перенаправления трафика. Пример:

````text
<IfModule mod_ssl.c>
    <VirtualHost *:443>
	# The ServerName directive sets the request scheme, hostname and port that
	# the server uses to identify itself. This is used when creating
	# redirection URLs. In the context of virtual hosts, the ServerName
	# specifies what hostname must appear in the request's Host: header to
	# match this virtual host. For the default virtual host (this file) this
	# value is not decisive as it is used as a last resort host regardless.
	# However, you must set it for any further virtual host explicitly.
	ServerName v.perm.ru

	ServerAdmin vasi.che@gmail.com
	DocumentRoot /var/www/main/

	# Available loglevels: trace8, ..., trace1, debug, info, notice, warn,
	# error, crit, alert, emerg.
	# It is also possible to configure the loglevel for particular
	# modules, e.g.
	LogLevel debug

	ErrorLog ${APACHE_LOG_DIR}/error.log
	CustomLog ${APACHE_LOG_DIR}/access.log combined

	# For most configuration files from conf-available/, which are
	# enabled or disabled at a global level, it is possible to
	# include a line for only one particular virtual host. For example the
	# following line enables the CGI configuration for this host only
	# after it has been globally disabled with "a2disconf".
	#Include conf-available/serve-cgi-bin.conf

	#ServerName v.perm.ru
	SSLEngine on
	
	#SSLProxyEngine On
	#ProxyPreserveHost on
	#ProxyRequests off
	
	SSLCertificateFile /etc/letsencrypt/live/v.perm.ru/cert.pem
	#SSLCertificateFile /etc/letsencrypt/live/v.perm.ru/cert.pem
	SSLCertificateChainFile /etc/letsencrypt/live/v.perm.ru/fullchain.pem
	SSLCertificateKeyFile /etc/letsencrypt/live/v.perm.ru/privkey.pem
	SSLCACertificateFile /etc/letsencrypt/live/v.perm.ru/chain.pem
	Include /etc/letsencrypt/options-ssl-apache.conf

	# Проксирование запросов на Spring Boot (работает по HTTP на localhost:8089)
	# Снаружи доступно по https://v.perm.ru/hradmin
	# 192.168.1.20:8888 - адрес машнины во внутренней сети с запущенным сервисом 
	ProxyPreserveHost On
	ProxyPass /hradmin http://192.168.1.20:8089
	ProxyPassReverse /hradmin http://192.168.1.20:8089
	# Передача информации о протоколе (важно для Spring Boot)
	RequestHeader set X-Forwarded-Proto https

	# Дополнительные настройки безопасности и логирования
	Protocols h2 http/1.1
	SSLProtocol all -SSLv3 -TLSv1 -TLSv1.1
	ErrorLog ${APACHE_LOG_DIR}/spring-proxy-error.log
	CustomLog ${APACHE_LOG_DIR}/spring-proxy.log combined
    </VirtualHost>

````

Полностью в [doc/https/000-default-le-ssl.conf](doc/https/000-default-le-ssl.conf)

<a id="links"></a>
### Ссылки

[FreeMarker шаблоны (habr)](https://habr.com/ru/articles/420549/)
[Альтернатива Freemarker - Velocity](https://velocity.apache.org/).

<a id="comments"></a>
### Примечания

<div class="rounded-md"> - скругленный углы
class="flex-1" - класс в Tailwind CSS, который позволяет элементу занимать равную долю доступного пространства в контейнере Flexbox.

При тестировании с mock, если используется any...(), то остальные поля должны быть заданы в виде типа eq(...)
Пример:

````java
verify(this.employeeRepository, times(1)).findByFiltersAndSort(eq("firstName1"), eq("lastName1"), eq("email1"), any());
````

[SVG иконки (пример стрелки вниз)](https://svgicons.com/icon/180/arrow-down)
[SVG иконки (пример стрелки влево)](https://svgicons.com/icon/187/arrow-left)


````text
<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"><title>Arrow-down SVG Icon</title><path fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 20V4m-7 9l7 7l7-7"/></svg>
````

[Диалоговое окно подтверждения](https://dev.to/andypeters/creating-a-modal-dialog-in-tailwindcss-and-alpinejs-bc5)

<a id="styles"></a>
### Стили

- py-2 = padding 8 px (*4)
- px-3 = padding 12 px (*4)
- mb-2 = margin buttom 8 px (*4)
- w-full - растянуть на всю доступную ширину
- max-w-6xl - определение максимальной ширины
- justify-center - динамическое центрирование по вертикали
- justify-end - прижать к правому краю

### Прижать кнопки к правой стороне

__text-right__ - стиль для выравнивания текста
__justify-end__ - работает по другому принципу, чем __text-right__.

````text
    <tr id="position-${position.id}" class="border-b border-gray-100 hover:bg-gray-50 transition">
        <td class="px-4 py-2 font-medium">${position.name}</td>
        <td class="px-4 py-2 text-right">                       <!-- !!!!!!!!!!!!!!!!!!!!!! -->
            <!-- Edit Action -->
            <a ...</a>
            <!-- Delete Action with Custom Modal -->
            <button ... </button>
        </td>
    </tr>
````

<a id="test_out"></a>
### Тестирование снаружи

Screen shot tool URL [https://iotools.cloud/tool/website-screenshot/](https://iotools.cloud/tool/website-screenshot/)

<a id="todo"></a>
### TODO

Мелкий шрифт на пагинации на телефоне.

Шрифты [https://tailwindcss.com/docs/font-size](https://tailwindcss.com/docs/font-size).

Freemaker assign value:

````text
<#assign value="\t\tweather\n\n">
<#compress>
${value}
Today is a wonderful day.
1 2   3       4     5
</#compress>
````

<a id="delete_js"></a>
### Удаление в JS

Выполнение DELETE запроса (совет [отсюда](https://stackoverflow.com/questions/24256051/delete-or-put-methods-in-thymeleaf)):

````javascript
<script th:inline="javascript">
    function sendDelete(url) {
        var xhttp = new XMLHttpRequest();
        xhttp.open("DELETE", url, true);
        xhttp.onload = function () {
            let responseURL = xhttp.responseURL;
            console.log("Redirecting to:", responseURL);
            window.location.replace(responseURL);
        };
        xhttp.send();
    }
</script>
````

Использование на страницах:

````html
<a type="button" th:with="url = @{<your_url>}" th:onclick="sendDelete([[${url}]])">Delete</a>
````


<a id="history"></a>
### История

Ветки:<br/>
v0.0.5 - работает CRUD (особенно удаление) позиций и сотрудников.
v0.0.8 - все работает, выложено и проверено на v.perm.ru.
v0.1.0 - добавлен service-слой, исправлены мобильные кнопки на iOS

<a id="other"></a>
### Разное

Нормально работает tools из браузера

Просмотреть скриншоты сайта:
- [https://convertico.com/website-screenshot/](https://convertico.com/website-screenshot/)
- для проверки ДОСТУПНОСТИ из web [https://convertico.com/website-screenshot/](https://convertico.com/website-screenshot/)
- [https://anytools.pro/ru/img/screenshot](https://anytools.pro/ru/img/screenshot)
- [https://screenshot.guru/](https://screenshot.guru/)
- [https://iotools.cloud/tool/website-screenshot/](https://iotools.cloud/tool/website-screenshot/)

<a id="PageSpeedInsights"></a>
### PageSpeedInsights

__PageSpeedInsights__ - Инструмент тестирования скорости загрузки и __качества__ html разметки [https://pagespeed.web.dev/analysis/https-v-perm-ru-hr_admin/wlfhga6g6l?hl=ru&form_factor=desktop](https://pagespeed.web.dev/analysis/https-v-perm-ru-hr_admin/wlfhga6g6l?hl=ru&form_factor=desktop)
Некоторые результаты работы PageSpeedInsights:

![doc/pagespeed/pagespeed_common.png](doc/pagespeed/pagespeed_common.png)

![doc/pagespeed/pagespeed_speed_result.png](doc/pagespeed/pagespeed_speed_result.png)

![doc/pagespeed/pagespeed_speed1.png](doc/pagespeed/pagespeed_1.png)

![doc/pagespeed/pagespeed_2.png](doc/pagespeed/pagespeed_2.png)

![doc/pagespeed/pagespeed_3.png](doc/pagespeed/pagespeed_3.png)

![doc/pagespeed/pagespeed_4.png](doc/pagespeed/pagespeed_4.png)

![doc/pagespeed/pagespeed_5.png](doc/pagespeed/pagespeed_5.png)

Просмотр commits  на github [https://github.com/cherepakhin/hr_admin/commits/v0.0.5](https://github.com/cherepakhin/hr_admin/commits/v0.0.5)

<a id="dialogs"></a>
### Диалоги

Простой диалог с сообщением:
````text
                                <!-- Delete Action with Confirmation -->
                                <a href="${springMacroRequestContext.contextPath}/positions/delete/${position.id}"
                                   onclick="return confirm('Вы уверены, что хотите удалить ${position.name} ?');"
                                   class="action-delete inline-flex items-center justify-center w-5 h-5 rounded-full hover:bg-red-100 transition text-red-600"
                                   viewBox="0 0 24 24"
                                   title="Удалить">
                                    <svg class="action-icon" xmlns="https://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                                    </svg>
                                </a>

````

Убрать скругления углов:

````text
.modal-container: border-radius: 0
.btn-cancel: border-radius: 0
.btn-delete: border-radius: 0
````

Диалог подтверждения удаления позиции:

![doc/dialog_delete_position.png](doc/dialog_delete_position.png)

[HTML код страницы с диалогом подтверждения удаления и комментариями](doc/view-source_127.0.0.1_8089_hr_admin_positions_.html)
 
Стиль "gap-4" - уместить 4 элемента  

<a id="mobile_screens"></a>
### Экраны для мобильных устройств

![doc/mobile_screens/all_employees.png](doc/mobile_screens/all_employees.png)

![doc/mobile_screens/delete_employee.png](doc/mobile_screens/delete_employee.png)

![doc/mobile_screens/find_employees.png](doc/mobile_screens/find_employees.png)

![doc/mobile_screens/list_employees.png](doc/mobile_screens/list_employees.png)

![doc/mobile_screens/new_employee.png](doc/mobile_screens/new_employee.png)

![doc/mobile_screens/positions.png](doc/mobile_screens/positions.png)

Toolbar на больших экранах слева, на маленьких снизу. Сделано с помощью CSS.
На самом деле, в программе есть две панели: __sidebar.ftl__ и __bottom-navigation.ftl__.
Внимание на свойство __md__ (middle device). 
Для больших экранов работает __sidebar.ftl__:
__id="sidebar" class="hidden md:flex ..."__ - по умолчанию скрыто (__hidden__), но на открыто на средних и больше экранах (__md:flex__).

Для маленьких экранов используется __bottom-navigation.ftl__: __class="md:hidden__ (__md__ - middle device) - скрыто на больших экранах.

Совет из интернета: Часто к md:flex добавляют другие утилиты для тонкой настройки. Например:
- md:shrink-0 — запрещает элементу сжиматься на средних и больших экранах.
- md:w-48 — задаёт ширину 48 rem на средних экранах и выше.

Другой способ адаптации к мобильным устройствам использовать свойство __Device__ из Spring MVC пример в проекте [https://github.com/cherepakhin/device-resolution](https://github.com/cherepakhin/device-resolution).
Суть в том, что в контроллере мы можем определить, на каком устройстве работает пользователь и в зависимости от этого отдавать разные представления.

<a id="sql_logs"></a>
### Включение логирование SQL запросов в application.yaml:

````yaml
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.orm.jdbc.bind: trace
````

Log:
````text
Hibernate: 
    insert 
    into
        employees
        (email, first_name, last_name, position_id, id) 
    values
        (?, ?, ?, ?, default)
23:54:07.281+05:00 TRACE 16885 --- [           main] org.hibernate.orm.jdbc.bind              : binding parameter (1:VARCHAR) <- [emp9@example.com]
23:54:07.282+05:00 TRACE 16885 --- [           main] org.hibernate.orm.jdbc.bind              : binding parameter (2:VARCHAR) <- [Name 9]
23:54:07.283+05:00 TRACE 16885 --- [           main] org.hibernate.orm.jdbc.bind              : binding parameter (3:VARCHAR) <- [Lastname 9]
23:54:07.293+05:00 TRACE 16885 --- [           main] org.hibernate.orm.jdbc.bind              : binding parameter (4:BIGINT) <- [3]
23:54:07.301+05:00  INFO 16885 --- [           main] n.g.s.f.initializer.DataInitializer      : Test data added.
````

<a id="linux_service"></a>
### Запуск как сервис в Linux

Описано здесь [Autostart сервиса в linux](https://v.perm.ru/index.php/instrumenty-devops/autostart-service).

Создать файл __/usr/lib/systemd/system/hradmin.service__:
v:/usr/lib/systemd/system# cat hradmin.service

````text
[Unit]
Description=hradmin
Wants=network-online.target
After=network-online.target
[Service]
Type=simple
User=vasi
Group=vasi
ExecReload=/bin/kill -HUP
ExecStart=/usr/lib/jvm/java-17-openjdk-amd64/bin/java -jar /home/vasi/temp/hr-admin-0.1.0.jar --server.port=8989
SyslogIdentifier=hradmin
StandardOutput=file:/var/log/hradmin.stdout.log
StandardError=file:/var/log/hradmin.stderr.log
Restart=always
[Install]
WantedBy=multi-user.target
````

Перечитать сервисы:

````shell
sudo systemctl daemon-reload
````

Включить сервис:

````shell
systemctl enable hradmin.service
````

Запустить сервис:

````shell
systemctl start hradmin.service
````

Log файлы в /var/log/hradmin.stderr.log , /var/log/hradmin.stdout.log .

<a id="mcp_vscode"></a>
### Подключение к MCP сервису для VS Code

Создать каталог .codeassistant в каталоге проекта. В нем создать файл mcp.json:

````json
{
  "mcpServers": {
    "github": {
      "type": "stdio",
      "command": "docker",
      "args": [
        "run",
        "-i",
        "--rm",
        "-e",
        "GITHUB_PERSONAL_ACCESS_TOKEN",
        "-e",
        "GITHUB_TOOLSETS",
        "-e",
        "GITHUB_READ_ONLY",
        "ghcr.io/github/github-mcp-server"
      ],
      "env": {
        "GITHUB_PERSONAL_ACCESS_TOKEN": "ТОКЕН_GITHUB",
        "GITHUB_TOOLSETS": "",
        "GITHUB_READ_ONLY": ""
      }
    }
  }
}
````

<a id="rules_agent"></a>
### AGENTS.MD

__Вопрос:__ Используется ли файл AGENTS.md инструментами разработки ИИ?
__Ответ:__ Да, AGENTS.md читается ИИ-ассистентом как источник правил проекта. 
Это видно из начального контекста — правила из этого файла (код-стайл, Lombok, аннотации, мапперы, исключения, тестирование, логирование) применяются к моей работе.
По сути, __AGENTS.md — это основной файл правил для ИИ-агентов в проекте__. В Readme.md он даже упоминается в секции #rules_agent.
Аналогично работают и другие rule-файлы:

__Вопрос:__ можно удалить hradmin_rules.md ?
__Ответ:__ Да, можно. hradmin_rules.md — дубликат правил, которые уже есть в AGENTS.md. В нём всего 3 секции (архитектура, тестирование, безопасность) — всё это уже покрыто в AGENTS.md.

__удалил в результате. НО: Он существует только в .gigacode/rules/hradmin_rules.md — это служебная копия для ИИ, её трогать не нужно.__ 

В итоге [AGENTS.md](AGENTS.md) — главный источник конвенций для ИИ-инструментов в этом проекте.


Другой пример AGENTS.md (скачал откуда-то):
````text
# Правила проекта
## Архитектура
- Используй слоистую архитектуру: controller, service, repository, model, dto.
- Бизнес-логика должна находиться в service-слое.
- Controller не должен напрямую обращаться к repository.
- названия методов должны быть глаголами в форме глагол + объект.
## Тестирование
- Для всех новых публичных методов создавай unit-тесты.
- Для API-изменений добавляй интеграционные тесты.
- Используй существующий стиль тестов проекта.
## Безопасность
- Не читай и не изменяй файлы .env, credentials.json, secrets.yaml.
- Не выводи секреты и токены в ответах.
- При изменении авторизации указывай возможные риски.
````

Итоговые правила (prompt: "покажи rules для агента"):

````text
# HR Admin Rules

## Архитектура
- Используй слоистую архитектуру: controller, service, repository, model, dto
- Бизнес-логика должна находиться в service-слое
- Controller не должен напрямую обращаться к repository
- Названия методов должны быть глаголами в форме "глагол + объект" (например: `createEmployee`, `deletePosition`)

## Тестирование
- Для всех новых публичных методов создавай unit-тесты
- Для API-изменений добавляй интеграционные тесты
- Используй существующий стиль тестов проекта (JUnit 5 + Mockito)
- Тесты пишутся в snake_case или camelCase для методов (например: `shouldListEmployeesWithPagination`, `create_employee_and_redirect`)

## Безопасность
- Не читай и не изменяй файлы `.env`, `credentials.json`, `secrets.yaml`
- Не выводи секреты и токены в ответах
- При изменении авторизации указывай возможные риски

## Код-стайл [AGENTS.md](./AGENTS.md)
- Индентация: 4 пробела
- Максимальная длина строки: 120 символов
- Используй IntelliJ IDEA default code style для Java
- Используем Lombok: `@RequiredArgsConstructor` для DI, `@Slf4j` для логирования
- Предпочитаем инициализацию final полей через конструктор
- Избегай `var` — предпочитай явные типы
- Избегай мутаций объектов, особенно в foreach и Stream API
- Используй ранний выход (early return) где возможно
- Избегай методов с `throws` — используй unchecked exceptions
- Контроллеры называются `...Controller`, сервисы — `...Service`, репозитории — `...Repository`
- Для шаблонов используем FreeMarker с расширением `.ftlh`
- View-имена храним в интерфейсе `NamesView`
````

__GIGACODE.md — краткая сводка (18 строк, 3 секции), AGENTS.md — детальный справочник (130+ строк).__

┌────────────────┬───────┬─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│ Файл           │ Строк │ Содержание                                                                                                              │
├────────────────┼───────┼─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┤
│                │       │ Полный справочник по стеку: архитектура, паттерны (DTO→Mapper→Entity, Pageable, Manual Validation,                      │
│ SKILL.md       │ 299   │ @RestControllerAdvice), конфигурация (dev/prod), тесты (Unit/MockMvc/DataJpaTest), сборка, развёртывание (Apache        │
│                │       │ HTTPS-прокси), структура проекта                                                                                        │
├────────────────┼───────┼─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┤
│ rules.md       │ 142   │ Правила: строгая слоистая архитектура (controller→service→repository), конвенции именования, валидация, обработка       │
│                │       │ исключений, тестирование (assertThrows, BDD-стиль), безопасность, FreeMarker-шаблоны, пагинация, логирование            │
├────────────────┼───────┼─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┤
│                │       │ Стиль кода: форматирование, импорты, структура класса, аннотации, Spring Boot паттерны (thin controller, interface+impl │
│ style-guide.md │ 228   │  service), FreeMarker (фрагменты, include/import), тесты (наименование, mock-стратегии), Checkstyle, Git (conventional  │
│                │       │ commits), зависимости                                                                                                   │
└────────────────┴───────┴─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘


    Все три файла обобщают паттерны проекта и написаны так, чтобы их можно было адаптировать под другие Spring Boot проекты.


<a id="gigaide_cloud"></a>
### GigaIde в облаке

GigaIde в облаке https://gigaide-dc9f0332-248f-4c32-954e-d029312d17ee.containerapps.ru/proxy/8089/hr_admin/https://gigaide-dc9f0332-248f-4c32-954e-d029312d17ee.containerapps.ru/proxy/8089/hr_admin/

<a id="voice_input"></a>
### Ввод голосом

На мобильных телефонах значения в текстовые поля можно вводить голосом при нажатии на иконку микрофона в правом верхнем углу клавиатуры.
Немного подробнее в проекте [https://github.com/cherepakhin/voice_to_text](https://github.com/cherepakhin/voice_to_text).

<a id="other_ui_project"></a>
### Подобные проекты

[https://v.perm.ru/shop/](https://v.perm.ru/shop)

Перед использованием проекта, запустить проект. 

<a id="about_auth"></a>
### Об авторизации

В этом проекте __НЕ__ реализована авторизация, и так много получилось.  
Пример авторизации можно посмотреть в [https://github.com/cherepakhin/registration-login-springboot-security-thymeleaf](https://github.com/cherepakhin/registration-login-springboot-security-thymeleaf) 
 или в проекте [https://github.com/cherepakhin/springboot-thymeleaf-security-demo](https://github.com/cherepakhin/springboot-thymeleaf-security-demo).

<a id="load_files"></a>
### Загрузка файлов

В этом проекте __НЕ__ реализована загрузка файлов. Пример можно посмотреть в [https://github.com/cherepakhin/spring_boot_mvc_upload_files](https://github.com/cherepakhin/spring_boot_mvc_upload_files).

### Иконка для iphone

````text
<link rel="apple-touch-icon" href="${springMacroRequestContext.contextPath}/favicon.ico">
````

### В каталоге .gigacode/ следующее:

plans/ — пустой каталог для планов реализации задач
rules/ — содержит файл hradmin_rules.md (дубликат правил проекта из корня)
settings.json — конфигурация разрешений:

`````text
{
  "permissions": {
    "allow": [
      "Bash(./mvnw *)",
      "Agent(general-purpose)"
    ]
  },
  "$version": 4
}
`````

разрешены команды ./mvnw * (Maven)
разрешены агенты general-purpose

__Это служебные папки, их управляет ИИ-ассистент, а не программист.__

plans/ — ИИ сам создаёт и удаляет файлы планов по ходу работы
rules/ — ИИ читает правила отсюда (дубликат из корня проекта)
settings.json — конфигурация разрешений для ИИ (какие команды и агенты доступны)

__Программисту не нужно вручную трогать эти файлы. Они игнорируются в обычной разработке и нужны только для работы GigaCode. Можно добавить .gigacode/ в .gitignore, если ещё не добавлено.__

### GIGACODE.MD

__Вопрос:__ Какой был бы GIGACODE.md для текущего проекта в начале разработки?
__Ответ:__ Вот какой был бы GIGACODE.md в начале разработки этого проекта:

````text
# HR Admin — GIGACODE Rules

## О проекте
HR Admin — веб-приложение для управления сотрудниками и должностями.
Spring Boot 3.3.0 + Freemarker + H2 + Tailwind CSS.

## Стек
- Java 17
- Spring Boot 3.3.0 (spring-boot-starter-web, freemarker, data-jpa, validation)
- H2 (встроенная БД)
- Freemarker (.ftlh)
- Tailwind CSS (CDN)
- JUnit 5 + Mockito + AssertJ
- MapStruct (static mappers)
- Lombok (@RequiredArgsConstructor, @Slf4j)

## Архитектура
Слои: controller → service → repository → model/dto.
- Controller: только HTTP, без прямой работы с repository.
- Service: бизнес-логика.
- Repository: JPA-интерфейсы.
- DTO: передача данных.
- Model: сущности JPA.
- NamesView: константы имён view.
- Методы — глаголы: `listEmployees`, `createEmployee`, `deletePosition`.

## Код-стайл
- 4 пробела, строка ≤ 120 символов.
- Явные типы (без `var`).
- `final` на параметрах и полях где возможно.
- Ранний return, без лишних `else`.
- `@Override` при переопределении.
- Без комментариев кроме cron, regex, TODO, GWT в тестах.
- Lombok: `@RequiredArgsConstructor` + `@Slf4j`. Без `@Data`.
- Static mappers: приватный конструктор, `toDto`/`toEntity`.
- Exception: unchecked, `@ControllerAdvice` глобально.

## Freemarker
- Расширение: `.ftlh` (XSS-защита).
- Все views включают: `<#include "fragments/sidebar.ftl">`.
- STATIC-ресурсы через `${springMacroRequestContext.contextPath}`.
- View-имена в константах NamesView.

## Тестирование
- JUnit 5 + Mockito.
- `@WebMvcTest(ControllerClass.class)` для контроллеров.
- `@SpringBootTest` для интеграции.
- `given/when/then` в тестах.
- snake_case или camelCase для имён методов.
- Без рефлексии и бизнес-логики в тестах.
- JaCoCo: покрытие ≥ 60%.

## Логирование
- `@Slf4j`, формат: `log.info("[Module] - ACTION: data: {}", value)`.
- Плейсхолдеры `{}`, без конкатенации.
- Без sensitive data в логах.

## Безопасность
- Не читать `.env`, `credentials.json`, `secrets.yaml`.
- Не выводить секреты в ответах.
- При изменении авторизации — указывать риски.

## Сборка и запуск
```bash
./mvnw clean package      # сборка
./mvnw test               # тесты
./mvnw checkstyle:check   # стиль
java -jar target/hradmin-0.1.0.jar   # запуск
````

### XSS-уязвимости

◆︎ Commit e5157cd создан. Исправлены XSS-уязвимости в 3 файлах:


    ┌─────────────────────┬──────────────────────┬────────────────────────────────┐
    │ Файл                │ Было                 │ Стало                          │
    ├─────────────────────┼──────────────────────┼────────────────────────────────┤
    │ show_employees.ftlh │ ${empl.lastName}     │ ${empl.lastName?js_string}     │
    ├─────────────────────┼──────────────────────┼────────────────────────────────┤
    │ employee_card.ftl   │ ${employee.lastName} │ ${employee.lastName?js_string} │
    ├─────────────────────┼──────────────────────┼────────────────────────────────┤
    │ show_positions.ftl  │ ${position.name}     │ ${position.name?js_string}     │
    └─────────────────────┴──────────────────────┴────────────────────────────────┘


Фильтр ?js_string в FreeMarker корректно экранирует специальные символы (кавычки, апострофы, переносы строк) при вставке в 
JavaScript-строки.  Если lastName содержит кавычку (например O'Brien), JavaScript ломается. Значение нужно экранировать через ?js_string: '${empl.lastName?js_string}'

### Проверка как выглядит сайт из интернета

[http://adaptivator.ru/?site=https%3A%2F%2Fv.perm.ru%2Fhradmin](http://adaptivator.ru/?site=https%3A%2F%2Fv.perm.ru%2Fhradmin)

### Что такое Context 54,8% used

 Это показатель использования контекстного окна (token budget).

    54,8% — это сколько токенов из доступного лимита уже занято:
     - Системные инструкции
     - История разговора
     - Прочитанные файлы
     - Мои ответы

    Оставшиеся ~45% — свободное место для новых сообщений. Когда контекст заполнится, старые сообщения будут автоматически урезаны или
    удалены, чтобы освободить место.


