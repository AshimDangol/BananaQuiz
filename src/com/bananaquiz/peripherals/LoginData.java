package com.bananaquiz.peripherals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// login logic, started from the TomatoFull example from the unit, extended by me
// hashing idea from https://stackoverflow.com/questions/33036467/sha-256-password-hashing-in-java
// session file works like a cookie, idea from week 5 slides on cookies
/** Salted password hashes, roles and a file-backed session token.
 */
public class LoginData {

	static final String USER_FILE = "users.txt";
	static final String SESSION_FILE = "session.cookie";
	static final long SESSION_MINS = 30;

	// one fixed folder so login works no matter where you start the app from
	static String dataDir() {
		String home = System.getProperty("user.home");
		java.io.File d = new java.io.File(home, ".bananaquiz");
		d.mkdirs();
		return d.getAbsolutePath();
	}

	static Path dataPath(String name) {
		return Paths.get(dataDir(), name);
	}

	Map<String, String> salts = new HashMap<String, String>();
	Map<String, String> hashes = new HashMap<String, String>();
	Map<String, String> roles = new HashMap<String, String>();

	/** Loads users and creates the seeded admin account if it is missing.
	 */
	public LoginData() {
		loadUsers();
		if (!hashes.containsKey("Ada")) {
			try {
				addUser("Ada", "hello23");
				roles.put("Ada", "admin");
				saveUsers();
			} catch (Exception e) {
				System.out.println("could not create default user");
			}
		}
		// old files had no role column, Ada stays admin
		if (!roles.containsKey("Ada")) {
			roles.put("Ada", "admin");
			// rewrite the file in the new 4 column format so this
			// only has to happen once
			saveUsers();
		}
	}

	String toHex(byte[] bytes) {
		String out = "";
		for (byte b : bytes) {
			String h = Integer.toHexString(b & 0xff);
			if (h.length() == 1) {
				out += "0";
			}
			out += h;
		}
		return out;
	}

	byte[] fromHex(String s) {
		int len = s.length();
		byte[] data = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
					+ Character.digit(s.charAt(i + 1), 16));
		}
		return data;
	}

	String hashWithSalt(String passwd, byte[] salt) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		md.update(salt);
		byte[] hashed = md.digest(passwd.getBytes("UTF-8"));
		return toHex(hashed);
	}

	void loadUsers() {
		Path p = dataPath(USER_FILE);
		if (!Files.exists(p)) {
			return;
		}
		try {
			for (String line : Files.readAllLines(p)) {
				String[] parts = line.split(":");
				if (parts.length == 3) {
					// old format had no role column, leave it out so the
					// upgrade below can spot Ada and keep her as admin
					salts.put(parts[0], parts[1]);
					hashes.put(parts[0], parts[2]);
				} else if (parts.length == 4) {
					salts.put(parts[0], parts[1]);
					hashes.put(parts[0], parts[2]);
					roles.put(parts[0], parts[3]);
				}
			}
		} catch (IOException e) {
			System.out.println("could not read " + USER_FILE);
		}
	}

	void saveUsers() {
		StringBuilder sb = new StringBuilder();
		for (String user : hashes.keySet()) {
			String role = roles.get(user);
			if (role == null) {
				role = "user";
			}
			sb.append(user + ":" + salts.get(user) + ":" + hashes.get(user) + ":" + role + "\n");
		}
		try {
			Files.write(dataPath(USER_FILE), sb.toString().getBytes("UTF-8"));
		} catch (IOException e) {
			System.out.println("could not write " + USER_FILE);
		}
	}

	/** @param username name to look up
	 * @return true when the name is registered
	 */
	public boolean userExists(String username) {
		return hashes.containsKey(username);
	}

	/** Adds a normal user with a fresh random salt.
	 * @param username name, no ':' or '='
	 * @param passwd password, at least 4 characters
	 * @return false when the name is taken or invalid
	 * @throws Exception if the password hash cannot be computed
	 */
	public boolean addUser(String username, String passwd) throws Exception {
		if (username == null || passwd == null) {
			return false;
		}
		username = username.trim();
		if (username.equals("") || passwd.length() < 4) {
			return false;
		}
		if (username.contains(":") || username.contains("=")) {
			return false;
		}
		if (userExists(username)) {
			return false;
		}
		SecureRandom rnd = new SecureRandom();
		byte[] salt = new byte[16];
		rnd.nextBytes(salt);
		String saltHex = toHex(salt);
		String hashHex = hashWithSalt(passwd, salt);
		salts.put(username, saltHex);
		hashes.put(username, hashHex);
		roles.put(username, "user");
		saveUsers();
		return true;
	}

	// roles are only ever set here or for Ada, never from a form
	/** @param username name to look up
	 * @return admin or user
	 */
	public String getRole(String username) {
		String r = roles.get(username);
		return r == null ? "user" : r;
	}

	/** @param username name to look up
	 * @return true for the admin role
	 */
	public boolean isAdmin(String username) {
		return getRole(username).equals("admin");
	}

	/** Alias used by the login form.
	 * @param username name to check
	 * @param passwd supplied password
	 * @return true when the password matches
	 */
	public boolean checkPassword(String username, String passwd) {
		return checkLogin(username, passwd);
	}

	/** Compares a salted hash against the stored one.
	 * @param username name to check
	 * @param passwd supplied password
	 * @return true when the password matches
	 */
	public boolean checkLogin(String username, String passwd) {
		if (username == null || passwd == null) {
			return false;
		}
		if (!hashes.containsKey(username)) {
			return false;
		}
		try {
			byte[] salt = fromHex(salts.get(username));
			String tryHash = hashWithSalt(passwd, salt);
			return tryHash.equals(hashes.get(username));
		} catch (Exception e) {
			return false;
		}
	}

	/** Writes a UUID token with a 30-minute expiry.
	 * @param username name to bind to the session
	 * @return the new token
	 */
	public String createSession(String username) {
		String token = UUID.randomUUID().toString();
		long expiry = System.currentTimeMillis() + SESSION_MINS * 60 * 1000;
		String line = token + ":" + username + ":" + expiry + "\n";
		try {
			Files.write(dataPath(SESSION_FILE), line.getBytes("UTF-8"),
					StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
			System.out.println("could not write session");
		}
		return token;
	}

	/** @return the session user while the token is unexpired, else null
	 */
	public String checkSession() {
		Path p = dataPath(SESSION_FILE);
		if (!Files.exists(p)) {
			return null;
		}
		try {
			String line = new String(Files.readAllBytes(p), "UTF-8").trim();
			String[] parts = line.split(":");
			if (parts.length < 3) {
				return null;
			}
			long expiry = Long.parseLong(parts[2]);
			if (System.currentTimeMillis() > expiry) {
				Files.deleteIfExists(p);
				return null;
			}
			String who = parts[1].trim();
			if (!hashes.containsKey(who)) {
				Files.deleteIfExists(p);
				return null;
			}
			return who;
		} catch (Exception e) {
			return null;
		}
	}

	/** @return milliseconds left in the saved session, 0 if missing or expired
	 */
	public long sessionMillisLeft() {
		Path p = dataPath(SESSION_FILE);
		if (!Files.exists(p)) {
			return 0;
		}
		try {
			String line = new String(Files.readAllBytes(p), "UTF-8").trim();
			String[] parts = line.split(":");
			if (parts.length < 3) {
				return 0;
			}
			return Math.max(0, Long.parseLong(parts[2]) - System.currentTimeMillis());
		} catch (Exception e) {
			return 0;
		}
	}

	/** @return true when a session cookie file exists on disk
	 */
	public boolean hasSessionFile() {
		return Files.exists(dataPath(SESSION_FILE));
	}

	/** Deletes the session file.
	 */
	public void clearSession() {
		try {
			Files.deleteIfExists(dataPath(SESSION_FILE));
		} catch (IOException e) {
			System.out.println("could not clear session");
		}
	}
}
