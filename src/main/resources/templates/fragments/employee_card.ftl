<#-- Employee Card Fragment -->
<#macro employeeCard employee>
<div class="bg-white padding-left_top_right-1em shadow-md border border-gray-100 transition-all duration-200">
    <div class="flex items-center mb-4">
        <div class="w-12 h-12 bg-gradient-to-r from-sky-700 to-sky-900 flex items-center justify-center text-white font-bold text-lg">
            ${employee.firstName[0]}
        </div>
        <div class="ml-4">
            <h3 class="text-lg font-semibold text-gray-800 hover:bg-gray-100 employees-list-item-padding">
                <a href="${springMacroRequestContext.contextPath}/employees/edit/${employee.id}">
                ${employee.firstName} ${employee.lastName}</a>
            </h3>
            <p class="text-sm text-gray-500 employees-list-item-padding">${employee.position.name}</p>
            <p class="text-sm text-gray-500 employees-list-item-padding">${employee.email}</p>
        </div>
    </div>
    <div class="flex justify-end gap-2">
        <a href="${springMacroRequestContext.contextPath}/employees/edit/${employee.id}"
           class="text-sky-900 hover:text-sky-700 hover:bg-gray-100 font-medium text-sm transition flex items-center gap-1 padding-1em">
           <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
           </svg>
           Изменить
        </a>
        <button onclick="openDeleteModal('${springMacroRequestContext.contextPath}/employees/delete/${employee.id}', '${employee.lastName?js_string}')"
            title="Удалить сотрудника"
            class="text-sky-900 hover:text-sky-700 hover:bg-gray-100 font-medium text-sm transition flex items-center gap-1 padding-left_top_right-1em">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
            </svg>
           Удалить
        </button>
    </div>
</div>
</#macro>
