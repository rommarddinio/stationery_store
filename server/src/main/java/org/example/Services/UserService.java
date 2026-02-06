package org.example.Services;

import org.example.DTO.Pair;
import org.example.DataAccessObjects.UserDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.User;
import org.example.Enums.ResponseStatus;
import org.example.Models.TCP.ServiceResponse;
import org.example.Utils.HashUtil;

import java.util.List;

public class UserService implements Service<User> {
    private final UserDAO userDAO = new UserDAO();
    private final SaleService saleService = new SaleService();
    private final RoleService roleService = new RoleService();
    private final StatusService statusService = new StatusService();

    public ServiceResponse<User> register(User user) {
        if (userDAO.findByLogin(user.getLogin()) != null) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "Пользователь с таким логином уже существует!", null);
        }
        if (userDAO.findByMail(user.getMail()) != null) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "На этот почтовый адрес уже зарегистрирован пользователь.", null);
        }
        if (userDAO.findByPhone(user.getPhone()) != null) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "На этот телефонный номер уже зарегистрирован пользователь.", null);
        }
        saleService.setDefaultSale(user);
        user.setPassword(HashUtil.hashPassword(user.getPassword()));
        user.setRole(roleService.setCustomer());
        User savedUser = userDAO.saveOrUpdate(user);
        return new ServiceResponse<>(ResponseStatus.OK, "Регистрация прошла успешно!", savedUser);
    }

    public ServiceResponse<User> login(User user) {
        User foundUser = userDAO.findByLogin(user.getLogin());
        if (foundUser !=null) {
            if (user.getRole().getValue().equals(foundUser.getRole().getValue())) {
                if (HashUtil.hashPassword(user.getPassword()).equals(foundUser.getPassword())) {
                    if (!foundUser.getStatus().getValue().equals("Активен") && !foundUser.getStatus().getValue().equals("Удалён")) {
                        return new ServiceResponse<>(ResponseStatus.ERROR, "Пользователь заблокирован! Свяжитесь с техподдержкой",
                                null);
                    }
                    return new ServiceResponse<>(ResponseStatus.OK, null, foundUser);
                } else {
                    return new ServiceResponse<>(ResponseStatus.ERROR, "Неверный пароль!", foundUser);
                }
            }
        }
        return new ServiceResponse<>(ResponseStatus.ERROR, "Пользователь не найден!", null);
    }

    public ServiceResponse<User> updateUser(User user) {
        user.setRole(roleService.findRoleByValue(user.getRole().getValue()));
        user.setStatus(statusService.findByValue(user.getStatus().getValue()));
        User foundUser = userDAO.findByLogin(user.getLogin());
        if (foundUser != null && foundUser.getShopUserId() != user.getShopUserId()) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "Пользователь с таким логином уже существует!", null);
        }
        foundUser = userDAO.findByMail(user.getMail());
        if (foundUser != null && foundUser.getShopUserId() != user.getShopUserId()) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "На этот почтовый адрес уже зарегистрирован пользователь.", null);
        }
        foundUser = userDAO.findByPhone(user.getPhone());
        if (foundUser != null && foundUser.getShopUserId() != user.getShopUserId()) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "На этот телефонный номер уже зарегистрирован пользователь.", null);
        }
        User updatedUser = saveEntity(user);
        return new ServiceResponse<>(ResponseStatus.OK, "Пользователь успешно обновлён!", updatedUser);
    }

    public void increaseAmountOfRansom(User user, Double summary) {
        Double amountOfRansom = user.getAmountOfRansom();
        if (amountOfRansom == null) amountOfRansom = 0.00;
        amountOfRansom+=summary;
        user.setAmountOfRansom(amountOfRansom);
        user.setSale(saleService.checkAndSetSale(amountOfRansom));
        updateUser(user);
    }

    public List<User> findCustomers() { return userDAO.findCustomers(); }

    public boolean luhnCheck(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }

    public ServiceResponse<User> addCardDetails(User user) {
        if (luhnCheck(user.getCardDetails())){
            userDAO.saveOrUpdate(user);
            return new ServiceResponse<>(ResponseStatus.OK, "Реквизиты успешно добавлены!", null);
        }
        return new ServiceResponse<>(ResponseStatus.ERROR, "Такой карты не существует!", null);
    }

    public ServiceResponse<User> setNewPassword (Pair<User, String> newUser) {
        User user = userDAO.findById(newUser.getValue1().getShopUserId());
        if (user.getPassword().equals(HashUtil.hashPassword(newUser.getValue1().getPassword()))) {
            user.setPassword(HashUtil.hashPassword(newUser.getValue2()));
            User updatedUser = userDAO.saveOrUpdate(user);
            return new ServiceResponse<> (ResponseStatus.OK, "Пароль успешно обновлён!", updatedUser);
        }
        return new ServiceResponse<> (ResponseStatus.ERROR, "Неверно введён старый пароль!", null);
    }

    public User saveEntity(User entity) {
        return userDAO.saveOrUpdate(entity);
    }

    public List<User> findAllEntities() {
        return userDAO.findAll();
    }

    public void deleteEntity(User entity) {
        userDAO.delete(entity);
    }
}
