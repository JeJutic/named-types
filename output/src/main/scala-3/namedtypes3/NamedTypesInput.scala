package namedtypes3

type Person = (name: String, age: Int)
type Line = (item: String, qty: Int)
type Order = (id: Int, line: Line)
type Box = (value: Int, label: String)

final case class Registration(person: Person)

class Plain(val studentId: Long, val course: String)

object NamedTypesInput {
  def register(person: Person): Unit = ()
  def direct(p: (name: String, age: Int)): Unit = ()
  def enrol(studentId: Long, course: String): Unit = ()
  def withValue(value: Int): Unit = ()
  def mixed(studentId: Long, course: String): Unit = ()
  def registerNamed(person: Person, count: Int): Unit = ()
  def applyTo(f: Int => Int): Int = f(1)
  def combine(f: Int => Int, n: Int): Int = f(n)

  extension (studentId: Long) def enrollIn(course: String): Unit = ()

  val name = "Ada"
  val age = 36
  val value = 1
  val label = "x"

  val a: Person = (name = "Ada", age = 36)
  val b: Person = (name, age)
  val c: Person = (name = "Ada", age = 36)
  val order: Order = (id = 1, line = (item = "x", qty = 2))
  val box: Box = (value = 1, label = "x")
  val box2: Box = (value, label)

  def make(): Person = (name = "Ada", age = 36)
  def makeNamed(): Person = (name, age)

  register(person = (name = "Bob", age = 1))
  register(person = (name, age))
  register(person = (name = "Bob", age = 1))
  direct(p = (name = "Bob", age = 1))
  val registration = Registration(person = (name = "Bob", age = 1))

  enrol(studentId = 1L, course = "CS")
  enrol(studentId = 2L, course = "CS")
  enrollIn(studentId = 1L)(course = "CS")
  1L.enrollIn(course = "CS")

  withValue(1)

  applyTo(x => x + 1)
  applyTo { x => x + 1 }
  combine(f = (x: Int) => x + 1, n = 2)

  val plus = 1 + 2                 // skipped: infix call
  new java.util.ArrayList[Int](4)  // skipped: Java constructor
  "abc".substring(1)               // skipped: Java method

  mixed(studentId = 1L, course = "CS")
  registerNamed(count = 1, person = (name = "Bob", age = 1))

  val fromAscribe = ((name = "Ada", age = 36): Person)

  val plain = Plain(studentId = 1L, course = "CS")
}
