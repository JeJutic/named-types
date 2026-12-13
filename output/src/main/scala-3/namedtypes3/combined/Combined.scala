package namedtypes3.combined

type Person = (name: String, age: Int)

object Combined {
  def register(person: Person): Unit = ()
  def enrol(studentId: Long, course: String): Unit = ()

  val name = "Ada"
  val age = 36
  val course = "CS"

  def handle(value: Person): Unit = value match {
    case (n, /*age*/ _) => ()
  }

  register(person = (name = "Bob", age = 1))
  enrol(studentId = 1L, course = course)
}
