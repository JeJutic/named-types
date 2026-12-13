/*
rules = [NamedTypes, NamedPatternMatching, NamedUnderscore]
*/
package namedtypes3.combined

type Person = (name: String, age: Int)

object Combined {
  def register(person: Person): Unit = ()
  def enrol(studentId: Long, course: String): Unit = ()

  val name = "Ada"
  val age = 36
  val course = "CS"

  def handle(value: Person): Unit = value match {
    case (n, _) => ()// assert: NamedPatternMatching
  }

  register(("Bob", 1))
  enrol(1L, course)
}
