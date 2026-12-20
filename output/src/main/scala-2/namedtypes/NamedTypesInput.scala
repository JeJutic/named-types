package namedtypes

object NamedTypesInput {
  def enrol(studentId: Long, course: String): Unit = ()
  def withValue(value: Int): Unit = ()
  def field(age: Int): Unit = ()
  def outer(count: Int): Unit = ()
  def inner(count: Int): Int = count
  def sum(xs: Int*): Int = xs.sum
  def curried(studentId: Long)(course: String): Unit = ()
  def tupleParam(p: (Int, Int), n: Int = 0): Int = p._1
  def defaulted(a: Int, b: Int = 0): Int = a
  def applyTo(f: Int => Int): Int = f(1)
  def combine(f: Int => Int, n: Int): Int = f(n)

  final case class Student(studentId: Long, course: String)
  final case class Person(age: Int) {
    def combine(other: Int): Int = age + other
  }

  val studentId = 1L
  val course = "CS101"
  val xs = 1
  val somebody = Person(age = 30)
  val person = Student(studentId = 1L, course = "x")

  enrol(studentId, course)
  enrol(studentId = 1L, course = course)
  enrol(course = course, studentId = 9L)
  enrol(studentId = 2L, course = course)

  new Student(studentId, course)
  new Student(studentId = 3L, course = course)
  Student.apply(studentId, course)
  Student.apply(studentId = 4L, course = course)
  Student(studentId, course)
  Student(studentId = 5L, course = course)
  person.copy(studentId = 6L, course = "y")
  person.copy(course = "z")

  field(somebody.age)
  field(age = 42)

  withValue(7)

  applyTo(x => x + 1)
  applyTo { x => x + 1 }
  combine(f = (x: Int) => x + 1, n = 2)

  sum(1, 2, 3)
  sum(xs)

  curried(studentId)(course)
  curried(studentId = 8L)(course)

  outer(count = inner(count = 1))

  tupleParam(p = (1, 2))               // single tuple argument, defaulted second param
  defaulted(a = 1)
  somebody combine 2               // skipped: infix call
  val plus = 1 + 2                 // skipped: infix call
  val plusDot = 1.+(2)             // skipped: symbolic method
  new java.util.ArrayList[Int](4)  // skipped: Java constructor
  "abc".substring(1)               // skipped: Java method

  val some = Some(1)
  val list = List(1, 2, 3)
  println("hello")
}
