package namedtypes

object NamedTypesModel {
  def enrol(studentId: Long, course: String): Unit = ()
  def enrol(studentId: String): Unit = ()
  def convert(studentId: Long): String = studentId.toString
  def convertWithImplicit(studentId: Long)(implicit offset: Long): String =
    (studentId + offset).toString
  def combine(another: Long, studentId: Long): String = studentId.toString
  def combine(f: Int => Int, n: Int): Int = f(n)
  object converter {
    def convert(studentId: Long): String = studentId.toString
  }

  def withValue(value: Int): Unit = ()
  def field(age: Int): Unit = ()
  def outer(count: Int): Unit = ()
  def inner(count: Int): Int = count
  def sum(xs: Int*): Int = xs.sum
  def curried(studentId: Long)(course: String): Unit = ()
  def tupleParam(p: (Int, Int), n: Int = 0): Int = p._1
  def defaulted(a: Int, b: Int = 0): Int = a
  def applyTo(f: Int => Int): Int = f(1)

  final case class Student(studentId: Long, course: String)
  final case class Person(age: Int) {
    def combine(other: Int): Int = age + other
  }

  implicit val offset: Long = 0L
  val studentId = 1L
  val another = 2L
  val course = "CS101"
  val xs = 1
  val somebody = Person(30)
  val person = Student(1L, "x")
}
