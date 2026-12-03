# Примеры FreeMarker

[Ссылка на статью](https://habr.com/ru/articles/420549/)

## Список элементов

**Шаблон:**

```html
<ul>
  <#list father as item>
      <li>${item}</li>
  </#list>
</ul>
```

**Java:**

```java
Map<String, Object> root = new HashMap<>();
root.put("father", Arrays.asList("Alexander", "Petrov", 47));
```

## Таблица с вложенным циклом

**Шаблон `hello_test.ftl`:**

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Hello ${name}!</title>
</head>
<body>

<input type="text" placeholder="${name}">

<table>
    <#list persons as row>
    <tr>
        <#list row as field>
            <td>${field}</td>
        </#list>
    </tr>
    </#list>
</table>

</body>
</html>
```

**Java:**

```java
@Component
public class CommandLine implements CommandLineRunner {

    @Autowired
    private Configuration configuration;

    public void run(String... args) {
        Map<String, Object> root = new HashMap<>();
        root.put("name", "Freemarker");

        List<List> persons = new ArrayList<>();
        persons.add(Arrays.asList("Alexander", "Petrov", 47));
        persons.add(Arrays.asList("Slava", "Petrov", 13));
        root.put("persons", persons);

        try {
            Template template = configuration.getTemplate("hello_test.ftl");
            Writer out = new OutputStreamWriter(System.out);
            template.process(root, out);
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
        }
    }
}
```

**Результат:**

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Hello Freemarker!</title>
</head>
<body>

<input type="text" placeholder="Freemarker">

<table>
    <tr>
            <td>Alexander</td>
            <td>Petrov</td>
            <td>47</td>
    </tr>
    <tr>
            <td>Slava</td>
            <td>Petrov</td>
            <td>13</td>
    </tr>
</table>
</body>
</html>
```

## Макросы

### Объявление макроса

**Файл `ui.ftl`:**

```html
<#-- textInput macro for html input -->
<#macro textInput id placeholder="" value="">
  <input type="text" id="${id}" placeholder="${placeholder}" value="${value}">
</#macro>

<#-- table macro for html table -->
<#macro table id rows>
<table id="${id}">
    <#list rows as row>
    <tr>
        <td>${row?index + 1}</td>
        <#list row as field>
            <td>${field}</td>
        </#list>
    </tr>
    </#list>
</table>
</#macro>
```

Ключевые слова: `<#macro>`, `</#macro>`. Параметры с значениями по умолчанию: `placeholder=""`.

### Подключение макроса

```html
<#import "ui.ftl" as ui/>
```

`ui` — алиас для использования.

### Вызов макроса

**Шаблон `hello.ftl`:**

```html
<#import "ui.ftl" as ui/>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Hello ${name}!</title>
</head>
<body>

<@ui.textInput id="name" placeholder="Enter name" value="${name}"/>
<@ui.table id="table1" rows=persons/>

</body>
</html>
```

## Важные замечания

- Расширения файлов FreeMarker должны быть **`ftlh`** (не `.ftl`).
- С расширением `.ftlh` автоматически активируется защита от XSS-атак (HTML-автоэкранирование).
