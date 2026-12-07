<!-- Confirmation Modal -->
<div id="deleteModal">
    <div class="modal-container">
        <div class="modal-title">
            <svg class="warning-icon" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
            Подтверждение удаления
        </div>
        <p>Вы уверены, что хотите удалить <span id="deleteName" class="font-medium"></span>?</p>
        <div class="modal-actions">
            <button onclick="closeDeleteModal()" class="btn-cancel">Отмена</button>
            <button id="confirmDeleteBtn" type="button" onclick="deleteEmployee()" class="btn-delete">Удалить</button>
        </div>
    </div>
</div>
<script>
    function openDeleteModal(url, name) {
        document.getElementById('confirmDeleteBtn').href = url;
        document.getElementById('deleteName').textContent = name;
        const modal = document.getElementById('deleteModal');
        modal.style.display = 'flex';
        setTimeout(() => modal.classList.add('show'), 10);
        document.body.style.overflow = 'hidden';
    }

    function closeDeleteModal() {
        const modal = document.getElementById('deleteModal');
        modal.classList.remove('show');
        setTimeout(() => {
            modal.style.display = 'none';
        }, 300);
        document.body.style.overflow = '';
    }

    function deleteEmployee() {
        console.log("Deleting...");
        const modal = document.getElementById('deleteModal');
        modal.classList.remove('show');
        setTimeout(() => {
            modal.style.display = 'none';
        }, 300);

        console.log(document.getElementById('confirmDeleteBtn').href);
        const xhr = new XMLHttpRequest();
        xhr.open('GET', document.getElementById('confirmDeleteBtn').href, false); // синхронный запрос
        xhr.send();

        document.body.style.overflow = '';
        location.reload();
    }

    window.onclick = function(event) {
        const modal = document.getElementById('confirmDeleteBtn');
        console.log(`Clicked confirmDeleteBtn`);

        if (event.target === modal && modal.classList.contains('show')) {
            closeDeleteModal();
        }
    }
</script>
