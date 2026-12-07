<!DOCTYPE html>
<html lang="en" class="h-full">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Фильтр сотрудников</title>

    <!-- Favicon -->
    <link rel="icon" href="${springMacroRequestContext.contextPath}/favicon.ico" type="image/x-icon">
    <link rel="shortcut icon" href="${springMacroRequestContext.contextPath}/favicon.ico" type="image/x-icon">

    <!--<script src="https://cdn.tailwindcss.com"></script>-->
    <script src="${springMacroRequestContext.contextPath}/js/tailwind.js"></script>

    <!-- Alpine.js for interactivity -->
    <!--<script src="https://unpkg.com/alpinejs@3.x.x/dist/cdn.min.js" defer></script>-->
    <script src="${springMacroRequestContext.contextPath}/js/cdn.min.js" defer></script>

    <!-- Inter Font -->
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="${springMacroRequestContext.contextPath}/css/hradmin.css" rel="stylesheet">

</head>
<body class="bg-gray-50 min-h-screen flex">
    <!-- Filter page -->

    <!-- Include Sidebar Fragment -->
    <#include "fragments/sidebar.ftl">
    <!-- End Include Sidebar Fragment -->

    <!-- Main Content -->
    <div class="flex-1 flex flex-col overflow-hidden pb-20">

         <div class="bg-sky-900 px-6 logo-padding text-white text-left py-4">
             <h2 class="text-2xl font-semibold">Найти сотрудников</h2>
         </div>

        <!-- Filter Form -->
        <main class="flex flex-1 flex-col p-6 flex items-start">
            <div class="bg-white shadow-xl border border-gray-100 w-full max-w-md p-6 space-y-6">

                <form method="GET" action="${springMacroRequestContext.contextPath}/employees/show_employees" class="space-y-5">

                    <!-- First Name -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Имя</label>
                        <input type="text"
                               name="firstName"
                               value="${firstName!}"
                               placeholder="Например: Анна"
                               class="w-full border border-gray-300 shadow-sm py-2 px-3 focus:outline-none focus:ring-0 focus:ring-sky-500 focus:border-sky-500">
                    </div>

                    <!-- Last Name -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Фамилия</label>
                        <input type="text"
                               name="lastName"
                               value="${lastName!}"
                               placeholder="Например: Иванова"
                               class="w-full border border-gray-300 shadow-sm py-2 px-3 focus:outline-none focus:ring-0 focus:ring-sky-500 focus:border-sky-500">
                    </div>

                    <!-- Email -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Email</label>
                        <input type="text"
                               name="email"
                               value="${email!}"
                               placeholder="Например: anna@example.com"
                               class="w-full border border-gray-300 shadow-sm py-2 px-3 focus:outline-none focus:ring-0 focus:ring-sky-500 focus:border-sky-500">
                    </div>
                    <!-- Position Filter -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Должность</label>
                        <select name="positionId" class="w-full border border-gray-300 shadow-sm py-2 px-3">
                            <option value="">Все</option>
                            <#list positions as pos>
                                <option value="${pos.id}" <#if (positionId!(-1)) == pos.id>selected="selected"</#if>>${pos.name}</option>
                            </#list>
                        </select>
                    </div>

                    <!-- Display Mode -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Отображение результатов</label>
                        <select name="displayMode" class="w-full border border-gray-300 shadow-sm py-2 px-3">
                            <option value="table" <#if (displayMode!) == "table">selected="selected"</#if>>Таблица</option>
                            <option value="cards" <#if (displayMode!) == "cards">selected="selected"</#if>>Карточки</option>
                        </select>
                    </div>
                    <!-- Buttons -->
                    <div class="flex gap-3 pt-2">
                        <button type="submit"
                                class="flex-1 bg-sky-900 text-white py-2 px-4 font-medium hover:bg-sky-800 transition">
                            Найти
                        </button>
                        <!-- Кнопка сброса параметров фильтра -->
                        <a href="${springMacroRequestContext.contextPath}/employees/show_employees"
                           class="flex-1 bg-gray-200 text-gray-700 py-2 px-4 font-medium text-center hover:bg-gray-300 transition">
                            Сбросить
                        </a>
                    </div>
                </form>
            </div>
        </main>
    </div>

    <!-- Include Bottom Navigation Fragment (mobile only) -->
    <#include "fragments/bottom-navigation.ftl">
    <!-- End Include Bottom Navigation Fragment -->
</body>
</html>