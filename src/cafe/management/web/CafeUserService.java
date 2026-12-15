package cafe.management.web;

import dao.userDao;
import java.sql.SQLException;
import model.user;
import org.springframework.stereotype.Service;

@Service
public class CafeUserService {
    public user login(String email, String password) throws SQLException {
        user account = userDao.login(email, password);
        if (account == null || !"true".equalsIgnoreCase(account.getStatus())) {
            return null;
        }
        return account;
    }

    public void register(String name, String email, String mobileNumber, String address,
            String password, String securityQuestion, String answer) throws SQLException {
        user account = new user();
        account.setName(name.trim());
        account.setEmail(email.trim());
        account.setMobileNumber(mobileNumber.trim());
        account.setAddress(address.trim());
        account.setPassword(password);
        account.setSecurityQuestion(securityQuestion);
        account.setAnswer(answer.trim());
        userDao.save(account);
    }
}
