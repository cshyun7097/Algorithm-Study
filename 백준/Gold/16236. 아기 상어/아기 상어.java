import java.awt.Point;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.StringTokenizer;

public class Main {
	static int N;
	static int[][] map;
	static int[] dx = { 0, 1, 0, -1 }, dy = { 1, 0, -1, 0 };
	static PriorityQueue<Fish> pq;
	static Shark shark;
	static boolean[][] visited;

	static class Fish {
		int x, y, distance;

		public Fish(int x, int y, int big) {
			this.x = x;
			this.y = y;
			this.distance = big;
		}
	}// end fish

	static class Shark {
		int x, y, cnt, big;

		void eat(Fish fish) {
			// 먹은 수 늘리기
			cnt++;

			// 몸크기랑 같으면 몸 1증가 및 횟수 초기화
			if (cnt == big) {
				big++;
				cnt = 0;
			}

			// 먹음 처리
			map[fish.x][fish.y] = 0;
			shark.x = fish.x;
			shark.y = fish.y;
		}

		public Shark(int x, int y, int cnt, int big) {
			this.x = x;
			this.y = y;
			this.cnt = cnt;
			this.big = big;
		}
	}// end shark

	public static void main(String[] args) throws NumberFormatException, IOException {
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = null;
		N = Integer.parseInt(br.readLine()); // map 크기
		map = new int[N][N];

		pq = new PriorityQueue<>((o1, o2) -> o1.x - o2.x != 0 ? o1.x - o2.x : o1.y - o2.y);
		for (int i = 0; i < N; i++) {
			st = new StringTokenizer(br.readLine());
			for (int j = 0; j < N; j++) {
				map[i][j] = Integer.parseInt(st.nextToken());
				if (map[i][j] == 9) {
					shark = new Shark(i, j, 0, 2);
					map[i][j] = 0;
				}
			}
		}

		int ans = 0;
		while (true) {
			// 먹을 수 있는 물고기 찾기
			pq.clear();
			bfs();

			// 기저조건
			if (pq.isEmpty())
				break;

			// 먹기
			Fish fish = pq.poll();
			shark.eat(fish);

			// 거리 추가하기
			ans += fish.distance;
		}
		System.out.println(ans);
	}// end main

	private static void bfs() {
		visited = new boolean[N][N];
		Queue<Fish> q = new LinkedList<>();
		int minDistance = Integer.MAX_VALUE;
		visited[shark.x][shark.y] = true;
		q.offer(new Fish(shark.x, shark.y, 0));

		while (!q.isEmpty()) {
			Fish cur = q.poll();
			int curX = cur.x;
			int curY = cur.y;
			if (cur.distance == minDistance)
				break;
			for (int d = 0; d < 4; d++) {
				int nx = curX + dx[d];
				int ny = curY + dy[d];
				if (!isIn(nx, ny) || map[nx][ny] > shark.big || visited[nx][ny])
					continue;

				// 상어의 크기와 물고기 크기가 같다면?
				// 이동만 가능
				if (map[nx][ny] == shark.big || map[nx][ny] == 0) {
					q.offer(new Fish(nx, ny, cur.distance + 1));
					visited[nx][ny] = true;

					// 상어의 크기보다 물고기가 작다면
					// 물고기 리스트에 넣어주고 최소거리 줄이기
				} else if (map[nx][ny] < shark.big) {
					pq.offer(new Fish(nx, ny, cur.distance + 1));
					minDistance = cur.distance + 1;
					visited[nx][ny] = true;
				}
			}
		}

	}// end bfs

	private static boolean isIn(int x, int y) {
		return x >= 0 && y >= 0 && x < N && y < N;
	}// end isIn
}