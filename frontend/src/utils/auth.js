const TOKEN_KEY = 'pet_token'
const USER_KEY = 'pet_user'

export function getUser() {
  const str = localStorage.getItem(USER_KEY)
  return str ? JSON.parse(str) : null
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function removeUser() {
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(TOKEN_KEY)
}

export function isLoggedIn() {
  return !!getUser()
}
