package db.migration;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Passwords used to be stored as plain text. Hash them in place, so that existing
 * users can sign in with the password they already have.
 */
public class V3__Hash_plaintext_passwords extends BaseJavaMigration {

	@Override
	public void migrate(Context context) throws Exception {
		Map<Long, String> plaintext = new LinkedHashMap<>();
		try (Statement select = context.getConnection().createStatement();
				ResultSet rows = select.executeQuery("select id, password from users")) {
			while (rows.next()) {
				plaintext.put(rows.getLong("id"), rows.getString("password"));
			}
		}

		PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
		try (PreparedStatement update = context.getConnection()
				.prepareStatement("update users set password = ? where id = ?")) {
			for (Map.Entry<Long, String> user : plaintext.entrySet()) {
				update.setString(1, encoder.encode(user.getValue()));
				update.setLong(2, user.getKey());
				update.executeUpdate();
			}
		}
	}

}
