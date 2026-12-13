package ru.perm.v.hradmin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class EmployeeCreateDTO {

    @NotBlank(message = "Имя обязательно")
    @Size(min = 3, max = 15, message = "Имя должно быть от 3 до 15 символов")
    private String firstName;

    @NotBlank(message = "Фамилия обязательна")
    @Size(min = 3, max = 20, message = "Фамилия должна быть от 3 до 20 символов")
    private String lastName;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Email должен быть валидным (например user@example.com)")
    private String email;

    @NotNull(message = "Выберите должность")
    private Long positionId;

    public EmployeeCreateDTO() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getPositionId() {
        return positionId;
    }

    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }
}
